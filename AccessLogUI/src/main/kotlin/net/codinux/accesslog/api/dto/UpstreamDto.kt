package net.codinux.accesslog.api.dto

data class UpstreamDto(
    val ingressNamespace: String? = null,
    val serviceName: String? = null,
)
