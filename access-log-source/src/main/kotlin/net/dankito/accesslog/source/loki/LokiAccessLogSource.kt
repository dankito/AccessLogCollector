package net.dankito.accesslog.source.loki

import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.LokiConfig
import net.codinux.log.loki.client.dto.SortOrder
import net.codinux.log.loki.model.days
import net.codinux.log.loki.service.LokiService
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.source.AccessLogSource
import net.dankito.datetime.Instant
import net.dankito.web.client.JavaHttpClientWebClient

open class LokiAccessLogSource(
    protected val endpoint: LokiEndpoint
) : AccessLogSource {

    protected val client: LokiClient = createClient(endpoint)

    protected val lokiService: LokiService = LokiService(client)


    override suspend fun getAccessLogAsync(): List<AccessLogEntry> {
        val response = lokiService.queryLogs(endpoint.accessLogLogQL, since = 30.days, direction = SortOrder.Backward, limit = LokiClient.LimitMaxValue)

        if (response.successfulAndBodySet) {
            return response.body!!.flatMap { result -> result.entries.mapNotNull {
                mapToAccessLog(it.timestamp, it.message, result.stream) }
            }
        }

        return emptyList()
    }

    protected open fun mapToAccessLog(timestamp: Instant, message: String, labels: Map<String, String>): AccessLogEntry? {
        // TODO
        return null
    }


    protected open fun createClient(endpoint: LokiEndpoint) = LokiClient(
        LokiConfig(endpoint.baseUrl, endpoint.authentication, endpoint.tenantId),
        JavaHttpClientWebClient()
    )

}