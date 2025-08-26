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
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource
import net.dankito.accesslog.source.parser.AccessLogParser
import net.dankito.accesslog.source.parser.CriLogFormatParser
import net.dankito.accesslog.source.parser.KlogLogFormatParser
import net.dankito.datetime.Instant
import net.dankito.web.client.JavaHttpClientWebClient
import net.dankito.web.client.WebClientResult
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
open class LokiAccessLogSource(
    protected val endpoint: LokiEndpoint,
    protected val accessLogParser: AccessLogParser = AccessLogParser.Default,
    protected val criLogFormatParser: CriLogFormatParser = CriLogFormatParser.Default,
    protected val klogLogFormatParser: KlogLogFormatParser = KlogLogFormatParser.Default,
) : AccessLogSource {

    protected val client: LokiClient = createClient(endpoint)

    protected val lokiService: LokiService = LokiService(client)

    protected val log by logger()


    override suspend fun getAccessLogAsync(options: GetAccessLogOptions): GetAccessLogEntriesResult {
        val lastRetrievedEntryTimestamp = options.lastRetrievedEntryTimestamp
        val context = LokiGetAccessLogContext(if (lastRetrievedEntryTimestamp == null) SortOrder.Backward else SortOrder.Forward)

        return try {
            val accessLogs = if (options.lastRetrievedEntryTimestamp == null) { // initial retrieval, no logs have been fetched before
                // as we cannot know the timestamp of the first log, on initial retrieval we have to search backward
                mapResponse(lokiService.queryLogs(endpoint.accessLogLogQL, since = PrometheusDuration.SinceMaxValue, direction = context.direction, limit = context.pageSize),
                    options, context)
            } else { // logs have been retrieved before, fetch only the newer, not already fetched ones
                getAccessLogAsync(options, context)
            }

            GetAccessLogEntriesResult(true, accessLogs, null, context.countRetrievedPages, context.countRetrievedLogLines)
        } catch (e: Throwable) {
            log.error(e) { "Could not fetch access logs from Loki source ${endpoint.name} ${endpoint.baseUrl}. Failed at page ${context.countRetrievedPages + 1}" }
            GetAccessLogEntriesResult(false, emptyList(), e, context.countRetrievedPages, context.countRetrievedLogLines)
        }
    }

    protected open suspend fun getAccessLogAsync(options: GetAccessLogOptions, context: LokiGetAccessLogContext): List<AccessLogEntry> {
        val start = if (context.direction == SortOrder.Forward) options.lastRetrievedEntryTimestamp!! else options.lastRetrievedEntryTimestamp!!.minusDays(PrometheusDuration.SinceMaxValue.duration.toLong())
        val end = if (context.direction == SortOrder.Forward) start.plusDays(PrometheusDuration.SinceMaxValue.duration.toLong()).let { if (it > Instant.now()) Instant.now() else it }
                    else options.lastRetrievedEntryTimestamp

        return mapResponse(lokiService.queryLogs(endpoint.accessLogLogQL, start.toLokiTimestamp(), end.toLokiTimestamp(), direction = context.direction, limit = context.pageSize),
            options, context)
    }

    protected open suspend fun mapResponse(response: WebClientResult<List<QueryLogResult>>, options: GetAccessLogOptions, context: LokiGetAccessLogContext): List<AccessLogEntry> =
        response.mapBodyOnSuccess { body ->
            val allEntries = body.flatMap { it.entries }

            context.countRetrievedPages++
            context.countRetrievedLogLines += allEntries.size

            allEntries.mapNotNull { mapToAccessLog(it.timestamp, it.message, options, context) }
                .let { mapped ->
                    log.info { "Retrieved page ${context.countRetrievedPages} which's ${allEntries.size} log lines contained ${mapped.size} access log entries" }

                    mapped + (if (allEntries.size < context.pageSize) emptyList()
                        else getAccessLogAsync(options.copy(lastRetrievedEntryTimestamp = mapped.minOf { it.timestamp }), context))
            }
        }.body ?: emptyList()

    protected open fun mapToAccessLog(timestamp: Instant, message: String, options: GetAccessLogOptions, context: LokiGetAccessLogContext): AccessLogEntry? =
        if (options.isInCriLogFormat) {
            val criLogLine = criLogFormatParser.parse(message)
            if (criLogLine == null && context.hasLoggedInvalidCriLogFormatDetected) {
                context.hasLoggedInvalidCriLogFormatDetected = true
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