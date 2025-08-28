package net.codinux.accesslog.config

import io.quarkus.runtime.Startup
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.annotation.PostConstruct
import jakarta.inject.Singleton
import net.codinux.accesslog.service.AccessLogService

@Startup
@Singleton
@RegisterForReflection(registerFullHierarchy = true, classNames = [
    // LokiService and LokiClient:
    "net.codinux.log.loki.client.dto.LokiResponse",

    // GeoLite2:
    "com.maxmind.geoip2.model.CountryResponse", "com.maxmind.geoip2.model.CityResponse", "com.maxmind.geoip2.model.AsnResponse",
    "com.maxmind.db.Metadata",

    // LokiClient:
    "kotlinx.serialization.json.JsonArray", "kotlinx.serialization.json.JsonArray.Companion",
    "kotlinx.serialization.json.JsonObject", "kotlinx.serialization.json.JsonObject.Companion",
    "kotlinx.serialization.json.JsonPrimitive", "kotlinx.serialization.json.JsonPrimitive.Companion",
    "kotlinx.serialization.json.JsonElement", "kotlinx.serialization.json.JsonElement.Companion",
])
class QuarkusConfig(
    private val service: AccessLogService
) {

    @PostConstruct
    fun init() {
        service.readNewAccessLogsOfAllSources()
    }

}