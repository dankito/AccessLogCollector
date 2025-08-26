package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.inject.Singleton
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity

@Singleton
class AccessLogSourceRepository : PanacheRepositoryBase<AccessLogSourceEntity, String>