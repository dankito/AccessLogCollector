package net.codinux.accesslog.api.dto

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.ws.rs.QueryParam
import org.eclipse.microprofile.openapi.annotations.media.Schema

// JAX-RS @BeanParam fields have to be mutable, therefore var instead of val, otherwise call to method fails.
@RegisterForReflection
data class AccessLogEntryFilter(
    @field:QueryParam("page")
    @field:Min(0)
    @field:Schema(description = "Page number (0-based)", minimum = "0", defaultValue = "0")
    var page: Int = 0,

    @field:QueryParam("pageSize")
    @field:Min(1)
    @field:Max(5000)
    @field:Schema(description = "Number of results per page", minimum = "1", maximum = "5000", defaultValue = "100")
    var pageSize: Int = 100,
) {
    override fun toString() = "Page $page of size $pageSize"
}