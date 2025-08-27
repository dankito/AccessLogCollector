package net.codinux.accesslog.api

import jakarta.ws.rs.BeanParam
import jakarta.ws.rs.Consumes
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import net.codinux.accesslog.api.dto.GetDistributionsfilter
import net.codinux.accesslog.service.AccessLogStatisticsService

@Path(PathConfig.AccessLogEntriesPath + "/distributions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
class AccessLogStatisticsResource(
    private val service: AccessLogStatisticsService
) {

    @GET
    fun getAllDistributions(@BeanParam filter: GetDistributionsfilter) =
        service.getAllDistributions(filter)


    @GET
    @Path("/country")
    fun getCountryDistribution() =
        service.getCountryDistribution()

    @GET
    @Path("/city")
    fun getCityDistribution() =
        service.getCityDistribution()

    @GET
    @Path("/ip")
    fun getIpDistribution() =
        service.getIpDistribution()

    @GET
    @Path("/userAgent")
    fun getUserAgentDistribution() =
        service.getUserAgentDistribution()

    @GET
    @Path("/path")
    fun getPathDistribution() =
        service.getPathDistribution()

    // TODO: does not work, statusCode Long cannot be mapped to String PropertyDistribution.value
//    @GET
//    @Path("/statusCode")
//    fun getStatusCodeDistribution() =
//        service.getStatusCodeDistribution()

}