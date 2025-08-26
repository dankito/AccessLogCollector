package net.dankito.accesslog.model

data class GetAccessLogEntriesResult(
    val accessLogEntries: List<AccessLogEntry>,

    val countRetrievedPages: Int? = null,
    val countRetrievedLogLines: Long? = null,
)