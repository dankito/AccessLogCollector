package net.codinux.accesslog.api

import jakarta.validation.Valid
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import net.codinux.accesslog.api.dto.AccessLogEntryDto
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.service.AccessLogService

@Path(PathConfig.BasePath)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class AccessLogResource(
    private val service: AccessLogService
) {

    @GET
    @Path("/log-entries")
    fun getAccessLogs(@Valid @BeanParam filter: AccessLogEntryFilter): List<AccessLogEntryDto> =
        service.getAccessLogs(filter)

}