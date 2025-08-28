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
    fun getCountryDistribution(@BeanParam filter: GetDistributionsfilter) =
        service.getCountryDistribution(filter)

    @GET
    @Path("/city")
    fun getCityDistribution(@BeanParam filter: GetDistributionsfilter) =
        service.getCityDistribution(filter)

    @GET
    @Path("/ip")
    fun getIpDistribution(@BeanParam filter: GetDistributionsfilter) =
        service.getIpDistribution(filter)

    @GET
    @Path("/userAgent")
    fun getUserAgentDistribution(@BeanParam filter: GetDistributionsfilter) =
        service.getUserAgentDistribution(filter)

    @GET
    @Path("/path")
    fun getPathDistribution(@BeanParam filter: GetDistributionsfilter) =
        service.getPathDistribution(filter)

    // TODO: does not work, statusCode Long cannot be mapped to String PropertyDistribution.value
//    @GET
//    @Path("/statusCode")
//    fun getStatusCodeDistribution() =
//        service.getStatusCodeDistribution()

}