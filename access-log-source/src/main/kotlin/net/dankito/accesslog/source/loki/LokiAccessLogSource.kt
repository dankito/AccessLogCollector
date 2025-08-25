package net.dankito.accesslog.source.loki

import net.codinux.log.logger
import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.LokiConfig
import net.codinux.log.loki.client.dto.SortOrder
import net.codinux.log.loki.extensions.toLokiTimestamp
import net.codinux.log.loki.model.PrometheusDuration
import net.codinux.log.loki.model.QueryLogResult
import net.codinux.log.loki.service.LokiService
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource
import net.dankito.accesslog.source.parser.AccessLogParser
import net.dankito.accesslog.source.parser.CriLogFormatParser
import net.dankito.accesslog.source.parser.KlogLogFormatParser
import net.dankito.datetime.Instant
import net.dankito.web.client.JavaHttpClientWebClient
import net.dankito.web.client.WebClientResult
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
open class LokiAccessLogSource(
    protected val endpoint: LokiEndpoint,
    protected val accessLogParser: AccessLogParser = AccessLogParser.Default,
    protected val criLogFormatParser: CriLogFormatParser = CriLogFormatParser.Default,
    protected val klogLogFormatParser: KlogLogFormatParser = KlogLogFormatParser.Default,
) : AccessLogSource {

    companion object {
        private const val MaxResultsPerRequest = LokiClient.LimitMaxValue
    }


    protected val client: LokiClient = createClient(endpoint)

    protected val lokiService: LokiService = LokiService(client)

    protected val log by logger()


    override suspend fun getAccessLogAsync(options: GetAccessLogOptions): List<AccessLogEntry> =
        if (options.lastRetrievedEntryTimestamp == null) { // initial retrieval, no logs have been fetched before
            // as we cannot know the timestamp of the first log, on initial retrieval we have to search backward
            mapResponse(lokiService.queryLogs(endpoint.accessLogLogQL, since = PrometheusDuration.SinceMaxValue, direction = SortOrder.Backward, limit = MaxResultsPerRequest),
                options, SortOrder.Backward, AtomicBoolean(false))
        } else { // logs have been retrieved before, fetch only the newer, not already fetched ones
            getAccessLogAsync(options, SortOrder.Forward, AtomicBoolean(false))
        }

    protected open suspend fun getAccessLogAsync(options: GetAccessLogOptions, direction: SortOrder, hasLoggedInvalidCriLogFormatDetected: AtomicBoolean): List<AccessLogEntry> {
        val start = if (direction == SortOrder.Forward) options.lastRetrievedEntryTimestamp!! else options.lastRetrievedEntryTimestamp!!.minusDays(PrometheusDuration.SinceMaxValue.duration.toLong())
        val end = if (direction == SortOrder.Forward) start.plusDays(PrometheusDuration.SinceMaxValue.duration.toLong()).let { if (it > Instant.now()) Instant.now() else it }
                    else options.lastRetrievedEntryTimestamp

        return mapResponse(lokiService.queryLogs(endpoint.accessLogLogQL, start.toLokiTimestamp(), end.toLokiTimestamp(), direction = direction, limit = LokiClient.LimitMaxValue),
            options, direction, hasLoggedInvalidCriLogFormatDetected)
    }

    protected open suspend fun mapResponse(response: WebClientResult<List<QueryLogResult>>, options: GetAccessLogOptions, direction: SortOrder, hasLoggedInvalidCriLogFormatDetected: AtomicBoolean): List<AccessLogEntry> =
        response.mapBodyOnSuccess { body ->
            val allEntries = body.flatMap { it.entries }
            allEntries.mapNotNull { mapToAccessLog(it.timestamp, it.message, options, hasLoggedInvalidCriLogFormatDetected) }
                .let { mapped ->
                    mapped + (if (allEntries.size < MaxResultsPerRequest) emptyList()
                        else getAccessLogAsync(options.copy(lastRetrievedEntryTimestamp = mapped.minOf { it.timestamp }), direction, hasLoggedInvalidCriLogFormatDetected))
            }
        }.body ?: emptyList()

    protected open fun mapToAccessLog(timestamp: Instant, message: String, options: GetAccessLogOptions,
                                      hasLoggedInvalidCriLogFormatDetected: AtomicBoolean): AccessLogEntry? =
        if (options.isInCriLogFormat) {
            val criLogLine = criLogFormatParser.parse(message)
            if (criLogLine == null && hasLoggedInvalidCriLogFormatDetected.compareAndSet(false, true)) {
                log.error { "Expected log line to be in CRI log format `<Timestamp ISO string> <stdout|stderr> <F|P> <message>`, but encountered invalid: $message" }
                log.error { "We continue parsing with original log line. This message is only logged once." }
            }

            mapToAccessLog(criLogLine?.timestamp ?: timestamp, criLogLine?.message ?: message, options)
        } else {
            mapToAccessLog(timestamp, message, options)
        }

    protected open fun mapToAccessLog(timestamp: Instant, message: String, options: GetAccessLogOptions): AccessLogEntry? =
        if (options.containsKlogLogLines && klogLogFormatParser.isProbablyKlogFormat(message)) {
            null
        } else {
            accessLogParser.parse(message)
        }


    protected open fun createClient(endpoint: LokiEndpoint) = LokiClient(
        LokiConfig(endpoint.baseUrl, endpoint.authentication, endpoint.tenantId),
        JavaHttpClientWebClient()
    )


    override fun toString() = "Loki access log source for $endpoint"

}