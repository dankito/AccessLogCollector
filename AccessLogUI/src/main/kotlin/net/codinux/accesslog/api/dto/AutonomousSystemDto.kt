package net.codinux.accesslog.api.dto

data class AutonomousSystemDto(
    val name: String,

    val organization: String? = null,
    val domain: String? = null,
) {
    override fun toString() = "$name (${domain ?: "N/A"})"
}