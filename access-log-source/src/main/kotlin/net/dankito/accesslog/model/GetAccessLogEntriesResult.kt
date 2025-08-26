package net.dankito.accesslog.model

data class GetAccessLogEntriesResult(
    val successful: Boolean,

    val accessLogEntries: List<AccessLogEntry>,
    val error: Throwable?,

    val countRetrievedPages: Int? = null,
    val countRetrievedLogLines: Long? = null,
)