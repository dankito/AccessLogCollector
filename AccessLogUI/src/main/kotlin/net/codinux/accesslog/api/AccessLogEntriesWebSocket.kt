package net.codinux.accesslog.api

import io.quarkus.websockets.next.OnClose
import io.quarkus.websockets.next.OnError
import io.quarkus.websockets.next.OnOpen
import io.quarkus.websockets.next.OnTextMessage
import io.quarkus.websockets.next.WebSocket
import io.quarkus.websockets.next.WebSocketConnection
import io.quarkus.websockets.next.runtime.WebSocketConnectionBase
import net.codinux.accesslog.api.dto.AccessLogEntryDto
import net.codinux.accesslog.service.AccessLogService
import net.codinux.log.logger
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.datetime.toJavaInstant
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@WebSocket(path = PathConfig.AccessLogEntriesPath + "/live")
class AccessLogEntriesWebSocket(
    private val connection: WebSocketConnection,
    private val service: AccessLogService,
) {

    class ConnectionState(
        val filter: String,
        var lastRetrievedEntryTimestamp: Instant,
    )

    private val connectionStates = ConcurrentHashMap<WebSocketConnection, ConnectionState>()

    private val log by logger()

    init {
        service.addAccessLogsRetrievedListener { result ->
            if (result.successful && result.accessLogEntries.isNotEmpty()) {
                accessLogsRetrieved(result)
            }
        }
    }


    @OnOpen
    fun onOpen() {
        log.info { "WebSocket connection to ${getIdentifier(connection)} opened" }
    }

    @OnError
    fun onError(error: Throwable?, connection: WebSocketConnection) {
        log.error(error) { "Error on WebSocket connection to ${getIdentifier(connection)}" }

        connectionStates.remove(connection)
    }

    @OnClose
    fun onClosed(connection: WebSocketConnection) {
        log.info { "WebSocket connection to ${getIdentifier(connection)} closed" }

        connectionStates.remove(connection)
    }


    @OnTextMessage
    fun onFilterAccessLogsMessage(filter: String, connection: WebSocketConnection): List<AccessLogEntryDto> {
        val entries = service.getAccessLogs(filter)

        val lastRetrievedEntryTimestamp = (entries.maxOfOrNull { it.timestamp } ?: Instant.now())
        connectionStates[connection] = ConnectionState(filter, lastRetrievedEntryTimestamp.plusNanos(1))

        return entries
    }


    private fun accessLogsRetrieved(result: GetAccessLogEntriesResult) {
        connectionStates.toList().forEach { (connection, state) ->
            try {
                accessLogsRetrieved(result, connection, state)
            } catch (e: Throwable) {
                log.error(e) { "Could not handle access logs retrieved for WebSocket connection ${getIdentifier(connection)}" }
            }
        }
    }

    private fun accessLogsRetrieved(result: GetAccessLogEntriesResult, connection: WebSocketConnection, state: ConnectionState) {
        // TODO: this is not valid, filter log entries according to state.filter
        connection.sendTextAndAwait(result.accessLogEntries)

        state.lastRetrievedEntryTimestamp = result.accessLogEntries.maxOf { it.timestamp }.toJavaInstant().plusNanos(1)
    }


    private fun getIdentifier(connection: WebSocketConnection): String =
        ((connection as? WebSocketConnectionBase)?.id()?.let { "$it: " } ?: "") +
        connection.handshakeRequest().header("User-Agent")

}