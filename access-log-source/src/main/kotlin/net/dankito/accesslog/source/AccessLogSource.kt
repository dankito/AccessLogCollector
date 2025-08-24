package net.dankito.accesslog.source

import kotlinx.coroutines.runBlocking
import net.dankito.accesslog.model.AccessLogEntry

/**
 * Generic interface for a access log source, may it be a file, the Nginx stdout,
 * Kubernetes pod logs, logs of a centralized log storage like Loki, ...
 */
interface AccessLogSource {

    fun getAccessLog(): List<AccessLogEntry> = runBlocking {
        getAccessLogAsync()
    }

    suspend fun getAccessLogAsync(): List<AccessLogEntry>

}