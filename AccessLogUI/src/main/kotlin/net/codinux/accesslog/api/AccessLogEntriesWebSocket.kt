package net.codinux.accesslog.api

import io.quarkus.websockets.next.*
import io.quarkus.websockets.next.runtime.WebSocketConnectionBase
import net.codinux.accesslog.api.dto.WebSocketAccessLogEntriesDto
import net.codinux.accesslog.api.dto.WebSocketMessageType
import net.codinux.accesslog.service.AccessLogService
import net.codinux.log.logger
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@WebSocket(path = PathConfig.AccessLogEntriesPath + "/live")
class AccessLogEntriesWebSocket(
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
                accessLogsRetrieved()
            }
        }
    }


    @OnOpen
    fun onOpen(connection: WebSocketConnection) {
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
    fun onFilterAccessLogsMessage(filter: String, connection: WebSocketConnection): WebSocketAccessLogEntriesDto {
        val entries = service.getAccessLogs(filter)

        val lastRetrievedEntryTimestamp = (entries.maxOfOrNull { it.timestamp } ?: Instant.now())
        connectionStates[connection] = ConnectionState(filter, lastRetrievedEntryTimestamp)

        return WebSocketAccessLogEntriesDto(WebSocketMessageType.Initial, entries)
    }


    private fun accessLogsRetrieved() {
        connectionStates.toList().forEach { (connection, state) ->
            try {
                accessLogsRetrieved(connection, state)
            } catch (e: Throwable) {
                log.error(e) { "Could not handle access logs retrieved for WebSocket connection ${getIdentifier(connection)}" }
            }
        }
    }

    private fun accessLogsRetrieved(connection: WebSocketConnection, state: ConnectionState) {
        val dtos = service.getAccessLogs(state.filter, fromTime = state.lastRetrievedEntryTimestamp.plusNanos(1_000))
        if (dtos.isNotEmpty()) {
            connection.sendTextAndAwait(WebSocketAccessLogEntriesDto(WebSocketMessageType.Update, dtos))

            state.lastRetrievedEntryTimestamp = dtos.maxOf { it.timestamp }
        }
    }


    private fun getIdentifier(connection: WebSocketConnection): String =
        ((connection as? WebSocketConnectionBase)?.id()?.let { "$it: " } ?: "") +
        connection.handshakeRequest().header("User-Agent")

}