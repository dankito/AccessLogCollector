package net.codinux.accesslog.api.dto

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.ws.rs.QueryParam

// JAX-RS @BeanParam fields have to be mutable, therefore var instead of val, otherwise call to method fails.
@RegisterForReflection
data class AccessLogEntryFilter(
    @field:QueryParam("page")
    var page: Int = 0,
    @field:QueryParam("pageSize")
    var pageSize: Int = 100,
) {
    override fun toString() = "Page $page of size $pageSize"
}