package net.codinux.accesslog.service.model

import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity
import net.dankito.accesslog.source.AccessLogSource

data class AccessLogSourceWithEntity( // TODO: find a better name
    val name: String,
    val source: AccessLogSource,
    val entity: AccessLogSourceEntity,
) {
    override fun toString() = "$name ${entity.sourceUrl}"
}