package net.codinux.accesslog.service

import jakarta.inject.Singleton
import jakarta.transaction.Transactional
import net.codinux.accesslog.dataaccess.AccessLogSourceRepository
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceAuthentication
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType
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

    @Transactional
    fun deleteSource(sourceName: String) {
        repository.deleteById(sourceName)
    }

}