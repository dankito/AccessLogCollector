package net.codinux.accesslog.api

import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import net.codinux.accesslog.service.AccessLogService
import net.dankito.accesslog.model.AccessLogEntry

@Path(PathConfig.BasePath)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class AccessLogResource(
    private val service: AccessLogService
) {

    @GET
    @Path("/log-entries")
    fun getAccessLogs(): List<AccessLogEntry> =
        service.getAccessLogs()

}