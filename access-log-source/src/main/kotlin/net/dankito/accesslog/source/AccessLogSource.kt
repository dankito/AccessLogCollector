package net.dankito.accesslog.source

import kotlinx.coroutines.runBlocking
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.model.GetAccessLogOptions

/**
 * Generic interface for a access log source, may it be a file, the Nginx stdout,
 * Kubernetes pod logs, logs of a centralized log storage like Loki, ...
 */
interface AccessLogSource {

    fun getAccessLog(options: GetAccessLogOptions = GetAccessLogOptions.Default): GetAccessLogEntriesResult = runBlocking {
        getAccessLogAsync(options)
    }

    suspend fun getAccessLogAsync(options: GetAccessLogOptions = GetAccessLogOptions.Default): GetAccessLogEntriesResult

}