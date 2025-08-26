package net.codinux.accesslog.dataaccess

import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepository
import jakarta.inject.Singleton
import net.codinux.accesslog.dataaccess.entities.AccessLogSource

@Singleton
class AccessLogSourceRepository : PanacheRepository<AccessLogSource>