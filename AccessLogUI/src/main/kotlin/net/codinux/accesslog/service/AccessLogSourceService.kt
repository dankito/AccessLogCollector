package net.codinux.accesslog.service

import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.dataaccess.AccessLogSourceRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceAuthentication
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.source.loki.LokiEndpoint
import net.dankito.web.client.auth.BasicAuthAuthentication

@Singleton
class AccessLogSourceService(
    private val repository: AccessLogSourceRepository,
) {

    @Transactional
    fun getSources(): List<AccessLogSourceEntity> =
        repository.listAll()


    fun saveNewLokiAccessLogSource(lokiEndpoint: LokiEndpoint) {
        val source = AccessLogSourceEntity(
            lokiEndpoint.name, AccessLogSourceType.Loki,
            lokiEndpoint.baseUrl, lokiEndpoint.accessLogLogQL,
            (lokiEndpoint.authentication as? BasicAuthAuthentication)?.let { AccessLogSourceAuthentication(it.username, it.password) },
            lokiEndpoint.tenantId,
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

    @Transactional
    fun getSource(sourceName: String): AccessLogSourceEntity? =
        repository.findById(sourceName)?.also { source ->
            if (source.authentication?.basicAuthPassword != null) {
                source.authentication!!.basicAuthPassword = "****"
            }
        }

    @Transactional
    fun deleteSource(sourceName: String) {
        repository.deleteById(sourceName)
    }

}