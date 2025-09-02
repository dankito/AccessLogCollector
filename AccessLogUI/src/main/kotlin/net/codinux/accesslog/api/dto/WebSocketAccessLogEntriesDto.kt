package net.codinux.accesslog.api.dto

data class WebSocketAccessLogEntriesDto(
    val type: WebSocketMessageType,
    val entries: List<AccessLogEntryDto>,
)