package net.codinux.accesslog.model

data class AllDistributions(
    val countryDistribution: List<PropertyDistribution>,
    val cityDistribution: List<PropertyDistribution>,

    val ipDistribution: List<PropertyDistribution>,
    val userAgentDistribution: List<PropertyDistribution>,

    val pathDistribution: List<PropertyDistribution>,
)