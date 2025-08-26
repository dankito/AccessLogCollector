package net.dankito.accesslog.model

import net.dankito.datetime.Instant

data class GetAccessLogEntriesResult(
    val successful: Boolean,

    val accessLogEntries: List<AccessLogEntry>,
    val error: Throwable?,

    val endTimestamp: Instant? = null,
    val endId: String? = null,

    val countRetrievedPages: Int? = null,
    val countRetrievedLogLines: Long? = null,
)