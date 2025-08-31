package net.codinux.accesslog.dataaccess.entities

import jakarta.persistence.Embeddable

@Embeddable
class UpstreamEntity(
    val upstreamName: String,
    val alternativeUpstreamName: String? = null,

    val upstreamAddress: String? = null,

    val upstreamResponseStatusCode: Int? = null,
    val upstreamResponseBytes: Long? = null,
    val upstreamResponseDurationMicroseconds: Int? = null,

    val ingressNamespace: String? = null,
    val serviceName: String? = null,
    val servicePort: String? = null,
)
