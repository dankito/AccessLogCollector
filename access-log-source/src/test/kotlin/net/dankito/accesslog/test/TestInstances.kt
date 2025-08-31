package net.dankito.accesslog.test

import net.dankito.accesslog.source.loki.LokiSourceConfig

object TestInstances {

    // set your Loki connection data here
    val lokiSourceConfig = LokiSourceConfig(
        name = "Test Loki",
        baseUrl = "",
        accessLogLogQL = """{namespace="ingress-nginx"}""",

        authentication = null,
        tenantId = null,
    )

}