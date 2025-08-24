package net.dankito.accesslog.source.loki

import net.dankito.web.client.auth.Authentication

data class LokiEndpoint(
    val baseUrl: String,
    val accessLogLogQL: String = """{namespace="ingress-nginx"}""",

    val authentication: Authentication? = null,
    val tenantId: String? = null,
) {
    override fun toString() = baseUrl
}