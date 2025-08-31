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

    val upstreamIngressNamespace: String? = null,
    val upstreamServiceName: String? = null,
    val upstreamServicePort: String? = null,
)
