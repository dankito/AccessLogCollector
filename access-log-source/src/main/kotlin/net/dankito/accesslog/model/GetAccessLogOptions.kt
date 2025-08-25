package net.dankito.accesslog.model

import net.dankito.datetime.Instant

data class GetAccessLogOptions(
    val isInCriLogFormat: Boolean = false,
    val containsKlogLogLines: Boolean = false,

    val lastRetrievedEntryTimestamp: Instant? = null,
    val lastRetrievedEntryId: String? = null,
) {
    companion object {
        val Default = GetAccessLogOptions()
    }
}