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

@WebSocket(path = PathConfig.AccessLogEntriesPath + "/live")
class AccessLogEntriesWebSocket(
    private val connection: WebSocketConnection,
    private val service: AccessLogService,
) {

    private val log by logger()


    @OnOpen
    fun onOpen() {
        log.info { "WebSocket connection to ${getIdentifier(connection)} opened" }
    }

    @OnError
    fun onError(error: Throwable?, connection: WebSocketConnection) {
        log.error(error) { "Error on WebSocket connection to ${getIdentifier(connection)}" }
    }

    @OnClose
    fun onClosed() {
        log.info { "WebSocket connection to ${getIdentifier(connection)} closed" }
    }


    @OnTextMessage
    fun onFilterAccessLogsMessage(filter: String): List<AccessLogEntryDto> {
        val entries = service.getAccessLogs(filter)

        return entries
    }


    private fun getIdentifier(connection: WebSocketConnection): String =
        ((connection as? WebSocketConnectionBase)?.id()?.let { "$it: " } ?: "") +
        connection.handshakeRequest().header("User-Agent")

}