package net.codinux.accesslog.service

import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.dataaccess.AccessLogSourceRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceAuthentication
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.source.loki.LokiSourceConfig
import net.dankito.web.client.auth.BasicAuthAuthentication

@Singleton
class AccessLogSourceService(
    private val repository: AccessLogSourceRepository,
) {

    @Transactional
    fun getSources(): List<AccessLogSourceEntity> =
        repository.listAll()


    fun saveNewLokiAccessLogSource(config: LokiSourceConfig) {
        val source = AccessLogSourceEntity(
            config.name, AccessLogSourceType.Loki,
            config.baseUrl, config.accessLogLogQL,
            config.accessLogFormat, config.isInCriLogFormat, config.containsKlogLogLines,
            (config.authentication as? BasicAuthAuthentication)?.let { AccessLogSourceAuthentication(it.username, it.password) },
            config.tenantId,
            config.fromTime, config.toTime,
        )

        saveSource(source)
    }

    @Transactional
    fun saveSource(source: AccessLogSourceEntity) {
        repository.persist(source)
    }

    fun updateLastRetrievedEntryData(source: AccessLogSourceEntity, result: GetAccessLogEntriesResult) {
        if (result.endTimestamp != null) {
            repository.updateLastRetrievedEntryTimestamp(source, result.endTimestamp!!)
        }
        if (result.endId != null) {
            repository.updateLastRetrievedEntryId(source, result.endId!!)
        }
    }

    fun getSource(sourceName: String): AccessLogSourceEntity? =
        getSourceFromDb(sourceName)?.also { source ->
            if (source.authentication?.basicAuthPassword != null) {
                // do not set basic auth password in a @Transactional block as otherwise "****" will get saved as new password to db!
                source.authentication!!.basicAuthPassword = "****"
            }
        }

    @Transactional
    internal fun getSourceFromDb(sourceName: String): AccessLogSourceEntity? =
        repository.findById(sourceName)

    @Transactional
    fun deleteSource(sourceName: String) {
        repository.deleteById(sourceName)
    }

}