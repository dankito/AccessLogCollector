package net.dankito.accesslog.source.loki

import net.codinux.log.logger
import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.LokiConfig
import net.codinux.log.loki.client.dto.SortOrder
import net.codinux.log.loki.model.PrometheusDuration
import net.codinux.log.loki.service.LokiService
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource
import net.dankito.accesslog.source.parser.AccessLogParser
import net.dankito.accesslog.source.parser.CriLogFormatParser
import net.dankito.accesslog.source.parser.KlogLogFormatParser
import net.dankito.datetime.Instant
import net.dankito.web.client.JavaHttpClientWebClient
import kotlin.concurrent.atomics.AtomicBoolean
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


    override suspend fun getAccessLogAsync(options: GetAccessLogOptions): List<AccessLogEntry> =
        lokiService.queryLogs(endpoint.accessLogLogQL, since = PrometheusDuration.SinceMaxValue, direction = SortOrder.Backward, limit = LokiClient.LimitMaxValue)
            .mapBodyOnSuccess { body ->
                val hasLoggedInvalidCriLogFormatDetected = AtomicBoolean(false)

                body.flatMap { result -> result.entries.mapNotNull {
                    mapToAccessLog(it.timestamp, it.message, result.stream, options, hasLoggedInvalidCriLogFormatDetected) }
                }
            }.body ?: emptyList()

    protected open fun mapToAccessLog(timestamp: Instant, message: String, labels: Map<String, String>, options: GetAccessLogOptions,
                                      hasLoggedInvalidCriLogFormatDetected: AtomicBoolean): AccessLogEntry? =
        if (options.isInCriLogFormat) {
            val criLogLine = criLogFormatParser.parse(message)
            if (criLogLine == null && hasLoggedInvalidCriLogFormatDetected.compareAndSet(false, true)) {
                log.error { "Expected log line to be in CRI log format `<Timestamp ISO string> <stdout|stderr> <F|P> <message>`, but encountered invalid: $message" }
                log.error { "We continue parsing with original log line. This message is only logged once." }
            }

            mapToAccessLog(criLogLine?.timestamp ?: timestamp, criLogLine?.message ?: message, labels, options)
        } else {
            mapToAccessLog(timestamp, message, labels, options)
        }

    protected open fun mapToAccessLog(timestamp: Instant, message: String, labels: Map<String, String>, options: GetAccessLogOptions): AccessLogEntry? =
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