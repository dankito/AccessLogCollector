package net.codinux.accesslog.config

import io.quarkus.runtime.Startup
import jakarta.annotation.PostConstruct
import jakarta.inject.Singleton
import net.codinux.accesslog.service.AccessLogService

@Startup
@Singleton
class QuarkusConfig(
    private val service: AccessLogService
) {

    @PostConstruct
    fun init() {
        service.readNewAccessLogsOfAllSources()
    }

}