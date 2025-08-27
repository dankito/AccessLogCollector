package net.codinux.accesslog.api.dto

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.ws.rs.QueryParam
import org.eclipse.microprofile.openapi.annotations.media.Schema

@RegisterForReflection
class GetDistributionsfilter(
    @field:QueryParam("top")
    @field:Min(1)
    @field:Max(1000)
    @field:Schema(description = "Return at maximum n values per distribution", minimum = "1", defaultValue = "10", maximum = "1000")
    var top: Int = 10,
) {
    override fun toString() = "top = $top"
}