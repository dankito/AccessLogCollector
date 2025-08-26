package net.dankito.accesslog.test

import net.dankito.accesslog.source.loki.LokiEndpoint

object TestInstances {

    // set your Loki connection data here
    val lokiEndpoint = LokiEndpoint(
        name = "Test Loki",
        baseUrl = "",
        accessLogLogQL = """{namespace="ingress-nginx"}""",

        authentication = null,
        tenantId = null,
    )

}