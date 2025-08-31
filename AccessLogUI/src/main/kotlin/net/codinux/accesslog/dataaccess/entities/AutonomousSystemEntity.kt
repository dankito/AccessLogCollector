package net.codinux.accesslog.dataaccess.entities

import jakarta.persistence.Embeddable

@Embeddable
class AutonomousSystemEntity(
    val autonomousSystemNumber: Long,
    val name: String,

    val organization: String? = null,
    val domain: String? = null,
) {
    override fun toString() = "$name (${domain ?: "N/A"})"
}