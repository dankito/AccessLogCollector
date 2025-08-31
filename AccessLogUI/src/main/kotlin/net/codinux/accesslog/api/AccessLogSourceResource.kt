package net.codinux.accesslog.api

import jakarta.ws.rs.Consumes
import jakarta.ws.rs.DELETE
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import net.codinux.accesslog.api.dto.AccessLogSourceInfoDto
import net.codinux.accesslog.service.AccessLogSourceService
import net.dankito.accesslog.source.loki.LokiSourceConfig

@Path(PathConfig.BasePath + "/sources")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class AccessLogSourceResource(
    private val service: AccessLogSourceService
) {

    @GET
    fun getSourceNames(): List<AccessLogSourceInfoDto> =
        service.getSources().map {
            AccessLogSourceInfoDto(it.name, it.type)
        }


    @POST
    @Path("/loki")
    fun createLokiAccessLogSource(newLokiSource: LokiSourceConfig) =
        service.saveNewLokiAccessLogSource(newLokiSource)


    @GET
    @Path("/{name}")
    fun getSource(@PathParam("name") sourceName: String) =
        service.getSource(sourceName)

    @DELETE
    @Path("/{name}")
    fun deleteSource(@PathParam("name") sourceName: String) =
        service.deleteSource(sourceName)

}