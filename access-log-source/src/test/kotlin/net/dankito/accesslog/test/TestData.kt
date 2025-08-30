package net.dankito.accesslog.test

import net.dankito.datetime.LocalDateTime

object TestData {

    const val CommonLogFormatAccessLog = "127.0.0.1 ident alice [01/May/2025:07:20:10 +0000] \"GET /index.html HTTP/1.1\" 200 9481"

    const val NginxIngressAccessLog = "123.45.67.89 - UserName [24/Aug/2025:13:57:13 +0000] \"GET /loki/internal/ready HTTP/1.1\" 200 6 \"-\" \"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.0.0 Safari/537.36,codinux Loki Client\" 353 0.009 [monitoring-loki-3100] [] 10.244.2.144:3100 6 0.008 200 457bee746f26354bc9fc4dbed3e1d680"
    const val NginxIngressAccessLogRemoteHost = "123.45.67.89"
    const val NginxIngressAccessLogBasicAuthUser = "UserName"
    val NginxIngressAccessLogTimestamp = LocalDateTime(2025, 8, 24, 13, 57, 13).toInstantAtUtc()
    const val NginxIngressAccessLogHttpMethod = "GET"
    const val NginxIngressAccessLogPath = "/loki/internal/ready"
    const val NginxIngressAccessLogHttpVersion = "1.1"
    const val NginxIngressAccessLogHttpStatus = 200
    const val NginxIngressAccessLogBytesSent = 6L
    val NginxIngressAccessLogHttpReferer: String? = null
    const val NginxIngressAccessLogUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.0.0 Safari/537.36,codinux Loki Client"

}