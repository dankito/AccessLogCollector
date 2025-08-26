package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import jakarta.inject.Singleton
import net.codinux.accesslog.dataaccess.entities.AccessLogSourceEntity

@Singleton
class AccessLogSourceRepository : PanacheRepository<AccessLogSourceEntity>