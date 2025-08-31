package net.dankito.accesslog.source.loki

import net.dankito.web.client.auth.Authentication

data class LokiSourceConfig(
    val name: String,
    val baseUrl: String,
    val accessLogLogQL: String = """{namespace="ingress-nginx"} !~ `[IWEF]\d{4} \d\d:\d\d:\d\d`""",
//    val accessLogLogQL: String = """{namespace="ingress-nginx"} |~ `\d{1,3}\.\d{1,3}\.\d{1,3}.\d{1,3} - `""",

    val authentication: Authentication? = null,
    val tenantId: String? = null,
) {
    override fun toString() = "$name $baseUrl"
}