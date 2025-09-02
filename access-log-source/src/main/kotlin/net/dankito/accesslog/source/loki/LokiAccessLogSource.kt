package net.dankito.accesslog.source.loki

import net.codinux.log.logger
import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.LokiConfig
import net.codinux.log.loki.client.dto.SortOrder
import net.codinux.log.loki.client.dto.WebSocketTailMessage
import net.codinux.log.loki.extensions.toLokiTimestamp
import net.codinux.log.loki.model.PrometheusDuration
import net.codinux.log.loki.model.QueryLogResult
import net.codinux.log.loki.service.LokiService
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.AccessLogFormat
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.model.ParseLogLineResult
import net.dankito.accesslog.source.AccessLogSourceWithContinuousRetrieval
import net.dankito.accesslog.source.ContinuouslyRetrievingSource
import net.dankito.accesslog.source.parser.AccessLogParser
import net.dankito.accesslog.source.parser.CombinedLogFormatParser
import net.dankito.accesslog.source.parser.CommonLogFormatParser
import net.dankito.accesslog.source.parser.CriLogFormatParser
import net.dankito.accesslog.source.parser.KlogLogFormatParser
import net.dankito.accesslog.source.parser.NginxIngressDefaultAccessLogFormatParser
import net.dankito.accesslog.source.websocket.JavaHttpWebSocket
import net.dankito.accesslog.source.websocket.WebSocket
import net.dankito.datetime.Instant
import net.dankito.web.client.JavaHttpClientWebClient
import net.dankito.web.client.WebClientResult
import net.dankito.web.client.serialization.KotlinxJsonSerializer
import net.dankito.web.client.serialization.Serializer
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicReference

open class LokiAccessLogSource(
    protected val config: LokiSourceConfig,
    protected val criLogFormatParser: CriLogFormatParser = CriLogFormatParser.Default,
    protected val klogLogFormatParser: KlogLogFormatParser = KlogLogFormatParser.Default,
) : AccessLogSourceWithContinuousRetrieval {

    protected val accessLogParser: AccessLogParser = when (config.accessLogFormat) {
        AccessLogFormat.CommonLogFormat -> CommonLogFormatParser.Default
        AccessLogFormat.CombinedLogFormat -> CombinedLogFormatParser.Default
        AccessLogFormat.NginxIngressDefaultAccessLogFormat -> NginxIngressDefaultAccessLogFormatParser.Default
    }

    protected val client: LokiClient = createClient(config)

    protected val lokiService: LokiService = LokiService(client)

    protected val log by logger()


    /**
     * Do not call this method when no entries have been retrieved yet. In this case call [getAccessLogAsync] first.
     */
    override fun getAccessLogsContinuously(options: GetAccessLogOptions, logsReceived: (GetAccessLogEntriesResult) -> Unit): ContinuouslyRetrievingSource? {
        val start = options.lastRetrievedEntryTimestamp
        if (start == null) {
            log.warn { "Not starting continuous log retrieval from Loki as GetAccessLogOptions.lastRetrievedEntryTimestamp is not set. " +
                    "Loki only returns at maximum 1.000 old log entries, so if start timestamp is too far in the past most log entries get dropped. " +
                    "Call getAccessLogAsync() first." }
            return null
        }

        val url = config.baseUrl.replace("http", "ws").trimEnd('/') +
                "/loki/api/v1/tail?start=$start&delay_for=2&limit=${Int.MAX_VALUE}&query=${URLEncoder.encode(config.accessLogLogQL, Charsets.UTF_8)}"

        val context = LokiGetAccessLogContext(SortOrder.Forward, start)
        val webSocketHolder = AtomicReference<WebSocket?>(null)
        val webSocket = connectToWebSocket(url, context, logsReceived) { statusCode, reason ->
            checkIfShouldReconnectToWebSocket(statusCode, reason, url, context, logsReceived, webSocketHolder)
        }
        webSocketHolder.set(webSocket)

        return object : ContinuouslyRetrievingSource {
            override fun stop(reason: String?) {
                webSocketHolder.get()?.close(reason)
            }
        }
    }

    private fun connectToWebSocket(url: String, context: LokiGetAccessLogContext, logsReceived: (GetAccessLogEntriesResult) -> Unit,
                                   serializer: Serializer = KotlinxJsonSerializer(), onClose: (Int, String?) -> Unit): WebSocket {
        val webSocket = JavaHttpWebSocket(url, config.authentication)

        webSocket.onTextMessage { message ->
            handleWebSocketMessage(message, context, serializer, logsReceived)
        }

        webSocket.onError { error ->
            log.error(error) { "Retrieved error for WebSocket to Loki" }
        }

        webSocket.onClose { statusCode, reason ->
            log.info { "WebSocket to Loki has been closed: $statusCode, $reason" }
            onClose(statusCode, reason)
        }

        return webSocket
    }

    private fun checkIfShouldReconnectToWebSocket(statusCode: Int, reason: String?, url: String, context: LokiGetAccessLogContext,
                                                  logsReceived: (GetAccessLogEntriesResult) -> Unit, webSocketHolder: AtomicReference<WebSocket?>) {
        if (statusCode == 1011 && reason == "reached tail max duration limit") {
            webSocketHolder.set(connectToWebSocket(url, context, logsReceived) { statusCode, reason ->
                checkIfShouldReconnectToWebSocket(statusCode, reason, url, context, logsReceived, webSocketHolder)
            })

            log.info { "Reconnected to Loki WebSocket" }
        }
    }

    protected open fun handleWebSocketMessage(message: String, context: LokiGetAccessLogContext, serializer: Serializer, logsReceived: (GetAccessLogEntriesResult) -> Unit) {
        context.countRetrievedPages++

        val tailMessage = serializer.deserialize(message, WebSocketTailMessage::class)
        if (tailMessage.droppedEntries.isNotEmpty()) {
            log.warn { "WebSocket message indicates that ${tailMessage.droppedEntries.size} log entries have been dropped" }
        }

        val allEntries = tailMessage.streams.flatMap { it.values }
        val result = allEntries.map { entry -> parseAccessLog(entry.timestamp, entry.message, context) }
        val success = recordStatsAndGetSuccessfulOnes(result, context)

        context.countRetrievedLogLines += allEntries.size

        if (success.isNotEmpty()) {
            val lastRetrievedTimestamp = success.maxOf { it.timestamp }
            log.info { "Extracted ${success.size} access log entries from ${allEntries.size} log lines up to $lastRetrievedTimestamp" }

            logsReceived(GetAccessLogEntriesResult(true, success, null, lastRetrievedTimestamp, null, context.countRetrievedPages, context.countRetrievedLogLines))
        } else {
            log.warn { "Of ${allEntries.size} retrieved log lines could not map any to access log entry" }
        }
    }


    override suspend fun getAccessLogAsync(options: GetAccessLogOptions): GetAccessLogEntriesResult {
        val lastRetrievedEntryTimestamp = options.lastRetrievedEntryTimestamp
        val context = LokiGetAccessLogContext(if (lastRetrievedEntryTimestamp == null) SortOrder.Backward else SortOrder.Forward, lastRetrievedEntryTimestamp ?: Instant.now())

        return try {
            val accessLogs = if (lastRetrievedEntryTimestamp == null) { // initial retrieval, no logs have been fetched before
                // as we cannot know the timestamp of the first log, on initial retrieval we have to search backward
                mapResponse(lokiService.queryLogs(config.accessLogLogQL, since = PrometheusDuration.SinceMaxValue, direction = context.direction, limit = context.pageSize),
                    options, context)
            } else { // logs have been retrieved before, fetch only the newer, not already fetched ones
                getAccessLogAsync(options, context)
            }

            GetAccessLogEntriesResult(true, accessLogs, null, context.endTimestamp, null, context.countRetrievedPages, context.countRetrievedLogLines)
        } catch (e: Throwable) {
            log.error(e) { "Could not fetch access logs from Loki source ${config.name} ${config.baseUrl}. Failed at page ${context.countRetrievedPages + 1}" }
            GetAccessLogEntriesResult(false, emptyList(), e, context.endTimestamp, null, context.countRetrievedPages, context.countRetrievedLogLines)
        }
    }

    protected open suspend fun getAccessLogAsync(options: GetAccessLogOptions, context: LokiGetAccessLogContext): List<AccessLogEntry> {
        val start = if (context.direction == SortOrder.Forward) context.lastRetrievedEntryTimestamp else context.lastRetrievedEntryTimestamp.minusDays(PrometheusDuration.SinceMaxValue.duration.toLong())
        val end = if (context.direction == SortOrder.Forward) start.plusDays(PrometheusDuration.SinceMaxValue.duration.toLong()).let { if (it > Instant.now()) Instant.now() else it }
                    else context.lastRetrievedEntryTimestamp

        if (context.direction == SortOrder.Forward) {
            context.endTimestamp = end
        }

        return mapResponse(lokiService.queryLogs(config.accessLogLogQL, start.toLokiTimestamp(), end.toLokiTimestamp(), direction = context.direction, limit = context.pageSize),
            options, context)
    }

    protected open suspend fun mapResponse(response: WebClientResult<List<QueryLogResult>>, options: GetAccessLogOptions, context: LokiGetAccessLogContext): List<AccessLogEntry> {
        val mappedResponse = response.mapBodyOnSuccess { body ->
            val allEntries = body.flatMap { it.entries }

            context.countRetrievedPages++
            context.countRetrievedLogLines += allEntries.size

            if (allEntries.isNotEmpty()) {
                context.lastRetrievedEntryTimestamp = (if (context.direction == SortOrder.Forward) allEntries.maxOf { it.timestamp } else allEntries.minOf { it.timestamp })
                    .plusNanoseconds(if (context.direction == SortOrder.Forward) 1 else 0) // TODO: due to a bug in KmpDateTime we have to use 0 instead of -1
            }

            val result = allEntries.map { parseAccessLog(it.timestamp, it.message, context) }
            val success = recordStatsAndGetSuccessfulOnes(result, context)
            log.info { "Retrieved page ${context.countRetrievedPages.toString().padStart(2, '0')}: Extracted ${success.size} access log entries from ${allEntries.size} log lines" }

            success + (if (allEntries.size < context.pageSize) emptyList()
                    else getAccessLogAsync(options, context))
        }

        if (mappedResponse.error != null) {
            throw mappedResponse.error!!
        }

        return mappedResponse.body.orEmpty()
    }

    private fun recordStatsAndGetSuccessfulOnes(result: List<ParseLogLineResult>, context: LokiGetAccessLogContext): List<AccessLogEntry> {
        val successful = result.mapNotNull { it.entry }
        val failed = result.filterNot { it.successful }

        context.recordParsingAccessLogLineFailed(failed)

        return successful
    }

    protected open fun parseAccessLog(timestamp: Instant, message: String, context: LokiGetAccessLogContext): ParseLogLineResult =
        if (config.isInCriLogFormat) {
            val criLogLine = criLogFormatParser.parse(message)
            if (criLogLine == null && context.hasLoggedInvalidCriLogFormatDetected) {
                context.hasLoggedInvalidCriLogFormatDetected = true
                log.error { "Expected log line to be in CRI log format `<Timestamp ISO string> <stdout|stderr> <F|P> <message>`, but encountered invalid: $message" }
                log.error { "We continue parsing with original log line. This message is only logged once." }
            }
            context.recordCriLogFormatStat(criLogLine)

            parseUnwrappedAccessLog(criLogLine?.timestamp ?: timestamp, criLogLine?.message ?: message, context)
        } else {
            parseUnwrappedAccessLog(timestamp, message, context)
        }

    protected open fun parseUnwrappedAccessLog(timestamp: Instant, message: String, context: LokiGetAccessLogContext): ParseLogLineResult =
        if (config.containsKlogLogLines && klogLogFormatParser.isProbablyKlogFormat(message)) {
            ParseLogLineResult.isKlogFormat(message)
        } else {
            accessLogParser.parse(message)
        }


    protected open fun createClient(config: LokiSourceConfig) = LokiClient(
        LokiConfig(config.baseUrl, config.authentication, config.tenantId),
        JavaHttpClientWebClient()
    )


    override fun toString() = "Loki access log source for $config"

}