package net.dankito.accesslog.source

import kotlinx.coroutines.runBlocking
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions

/**
 * Generic interface for a access log source, may it be a file, the Nginx stdout,
 * Kubernetes pod logs, logs of a centralized log storage like Loki, ...
 */
interface AccessLogSource {

    fun getAccessLog(options: GetAccessLogOptions = GetAccessLogOptions.Default): List<AccessLogEntry> = runBlocking {
        getAccessLogAsync(options)
    }

    suspend fun getAccessLogAsync(options: GetAccessLogOptions = GetAccessLogOptions.Default): List<AccessLogEntry>

}