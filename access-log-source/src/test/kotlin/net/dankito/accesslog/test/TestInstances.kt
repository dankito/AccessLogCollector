package net.dankito.accesslog.test

import net.dankito.accesslog.source.loki.LokiSourceConfig

object TestInstances {

    // set your Loki connection data here
    val lokiSourceConfig = LokiSourceConfig(
        name = "Test Loki",
        baseUrl = "",
        accessLogLogQL = """{namespace="ingress-nginx"} !~ `[IWEF]\d{4} \d\d:\d\d:\d\d`""",
//        accessLogLogQL = """{namespace="ingress-nginx"} |~ `\d{1,3}\.\d{1,3}\.\d{1,3}.\d{1,3} - `""",

        authentication = null,
        tenantId = null,
    )

}