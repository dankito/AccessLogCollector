package net.codinux.accesslog.config

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.inject.Produces
import jakarta.inject.Singleton
import net.codinux.geoip.database.ProviderGeoIpInformation
import net.dankito.web.client.JavaHttpClientWebClient
//import net.dankito.web.client.KtorWebClient
import net.dankito.web.client.WebClient

@Singleton
@RegisterForReflection(registerFullHierarchy = true, targets = [
    // GeoIpApiRepository
    ProviderGeoIpInformation::class, ProviderGeoIpInformation.Companion::class,
], classNames = [
    // LokiService and LokiClient:
    "net.codinux.log.loki.client.dto.LokiResponse",
    "net.codinux.log.loki.client.dto.WebSocketTailMessage",
])
class QuarkusConfig {

    @Produces
    fun webClient(): WebClient =
        JavaHttpClientWebClient()
        // KtorWebClient(enableWebSocket = true)

}