package net.codinux.accesslog.service

import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource

@Singleton
class AccessLogService {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val log by logger()


    private val accessLogs = mutableListOf<AccessLogEntry>() // TODO: remove again and replace by database queries


    fun getAccessLogs(): List<AccessLogEntry> =
        accessLogs // TODO: read from database


    fun readNewAccessLogsOfAllSources() = try {
        val sources = getSources()
        sources.forEach { source ->
            coroutineScope.launch {
                try {
                    val accessLogs = readAccessLogsOfSource(source)
                    saveAccessLogs(source, accessLogs)

                    log.info { "Retrieved and saved ${accessLogs.size} new access logs from source '$source'." }
                } catch (e: Throwable) {
                    log.error(e) { "Could not read access logs of source '$source'" }
                }
            }
        }
    } catch (e: Throwable) {
        log.error(e) { "Could not read access logs" }
    }

    private suspend fun readAccessLogsOfSource(source: AccessLogSource) =
        // TODO: make options configurable
        source.getAccessLogAsync(GetAccessLogOptions(true, true))

    private fun saveAccessLogs(source: AccessLogSource, accessLogs: List<AccessLogEntry>) {
        // TODO: save in database
        this.accessLogs.addAll(accessLogs)
    }


    // TODO: read from database
    private fun getSources(): List<AccessLogSource> = listOf(

    )

}