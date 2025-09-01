package net.codinux.accesslog.api

import jakarta.validation.Valid
import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import net.codinux.accesslog.api.dto.AccessLogEntryDto
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.accesslog.service.AccessLogService

@Path(PathConfig.AccessLogEntriesPath)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class AccessLogEntriesResource(
    private val service: AccessLogService
) {

    @GET
    fun getAccessLogs(
        @Valid @BeanParam filter: AccessLogEntryFilter,
        @QueryParam("filter") filterString: String? = null
    ): List<AccessLogEntryDto> = when {
        filterString != null -> service.getAccessLogs(filterString, filter.page, filter.pageSize)
        else -> service.getAccessLogs(filter)
    }

}