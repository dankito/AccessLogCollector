package net.codinux.accesslog.service

import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.codinux.accesslog.dataaccess.AccessLogEntryRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogEntryEntity
import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.source.AccessLogSource

@Singleton
class AccessLogService(
    private val repository: AccessLogEntryRepository
) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val log by logger()


    fun getAccessLogs(): List<AccessLogEntry> =
        repository.getAll().map { map(it) }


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

    private fun saveAccessLogs(source: AccessLogSource, accessLogs: List<AccessLogEntry>) = try {
        repository.saveAll(accessLogs.map { map(it, source) })
    } catch (e: Throwable) {
        log.error(e) { "Could not save ${accessLogs.size} access logs entries for source '$source'." }
    }


    private fun map(entry: AccessLogEntry, source: AccessLogSource) = AccessLogEntryEntity(
        entry.timestamp.toJavaInstant(),
        entry.callerIpAddress, entry.userAgent, entry.path, entry.statusCode,
        entry.username, entry.upstream, entry.bytesSent
    )

    private fun map(entry: AccessLogEntryEntity) = AccessLogEntry(
        entry.timestamp.toKmpInstant(),
        entry.callerIpAddress, entry.userAgent, entry.path, entry.statusCode,
        entry.username, entry.username, entry.bytesSent
    )


    // TODO: read from database
    private fun getSources(): List<AccessLogSource> = listOf(

    )

}