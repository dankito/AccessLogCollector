package net.dankito.accesslog.source.loki

import net.dankito.accesslog.model.AccessLogFormat
import net.dankito.web.client.auth.Authentication
import java.time.Instant

data class LokiSourceConfig(
    val name: String,
    val baseUrl: String,
    val accessLogLogQL: String = """{namespace="ingress-nginx"} !~ `[IWEF]\d{4} \d\d:\d\d:\d\d`""",
//    val accessLogLogQL: String = """{namespace="ingress-nginx"} |~ `\d{1,3}\.\d{1,3}\.\d{1,3}.\d{1,3} - `""",

    val accessLogFormat: AccessLogFormat = AccessLogFormat.CombinedLogFormat, // Combined Log Format is the most commonly used access log format
    val isInCriLogFormat: Boolean = false,
    val containsKlogLogLines: Boolean = false,

    val authentication: Authentication? = null,
    val tenantId: String? = null,

    // added already so that they get saved to databased but not applied yet in LokiAccessLogSource
    val fromTime: Instant? = null,
    val toTime: Instant? = null,
) {
    override fun toString() = "$name $baseUrl"
}