package net.codinux.accesslog.api.dto

import net.codinux.accesslog.dataaccess.entities.AccessLogSourceType

data class AccessLogSourceInfoDto(
    val name: String,
    val type: AccessLogSourceType,
)