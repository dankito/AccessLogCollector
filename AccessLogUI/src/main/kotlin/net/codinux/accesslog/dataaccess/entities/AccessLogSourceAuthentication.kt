package net.codinux.accesslog.dataaccess.entities

import jakarta.persistence.Embeddable

@Embeddable
class AccessLogSourceAuthentication(
    var basicAuthUsername: String? = null,
    var basicAuthPassword: String? = null,
)