package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import net.dankito.accesslog.test.TestData
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class NginxIngressDefaultAccessLogFormatParserTest {

    private val underTest = NginxIngressDefaultAccessLogFormatParser()


    @Test
    fun parseNginxIngressAccessLog() {
        val result = underTest.parse(TestData.NginxIngressAccessLog)

        assertThat(result).isNotNull()

        assertThat(result!!::clientIpOrDomain).isEqualByComparingTo(TestData.NginxIngressAccessLogClientIp)
        assertThat(result::basicAuthUsername).isEqualTo(TestData.NginxIngressAccessLogBasicAuthUser)
        assertThat(result::timestamp).isEqualTo(TestData.NginxIngressAccessLogTimestamp)

        assertThat(result::httpMethod).isEqualTo(TestData.NginxIngressAccessLogHttpMethod)
        assertThat(result::requestedPath).isEqualTo(TestData.NginxIngressAccessLogPath)
        assertThat(result::httpVersion).isEqualTo(TestData.NginxIngressAccessLogHttpVersion)

        assertThat(result::responseStatusCode).isEqualTo(TestData.NginxIngressAccessLogHttpStatus)
        assertThat(result::responseBodyBytes).isEqualTo(TestData.NginxIngressAccessLogBytesSent)

        assertThat(result::httpReferer).isEqualTo(TestData.NginxIngressAccessLogHttpReferer)
        assertThat(result::userAgent).isEqualTo(TestData.NginxIngressAccessLogUserAgent)

        assertThat(result::requestLength).isEqualTo(353)
        assertThat(result::requestDuration).isEqualTo(9.milliseconds)

        assertThat(result::upstream).isNotNull()
        assertThat(result.upstream!!::upstreamName).isEqualTo("monitoring-loki-3100")
        assertThat(result.upstream::alternativeUpstreamName).isNull()
        assertThat(result.upstream::upstreamAddress).isEqualTo("10.244.2.144:3100")
        assertThat(result.upstream::upstreamResponseBytes).isEqualTo(6)
        assertThat(result.upstream::upstreamResponseDuration).isEqualTo(8.milliseconds)
        assertThat(result.upstream::upstreamResponseStatusCode).isEqualTo(200)

        assertThat(result.upstream::ingressNamespace).isEqualTo("monitoring")
        assertThat(result.upstream::serviceName).isEqualTo("loki")
        assertThat(result.upstream::servicePort).isEqualTo("3100")

        assertThat(result::requestId).isEqualTo("457bee746f26354bc9fc4dbed3e1d680")

        assertThat(result.restOfLine).isNull()
        assertThat(result::parsedLogLine).isEqualTo(TestData.NginxIngressAccessLog)
    }


    @Test
    fun requestWithoutUpstreamDoesNotCauseErrors() {
        val result = underTest.parse("""10.244.4.1 - - [29/Aug/2025:23:03:58 +0000] "OPTIONS / HTTP/1.0" 400 150 "-" "-" 0 0.009 [] [] - - - - 9112aa373ede8d8babdcd43b550e3b87""")

        assertThat(result).isNotNull()
        assertThat(result!!::httpMethod).isEqualTo("OPTIONS")
        assertThat(result::requestedPath).isEqualTo("/")
        assertThat(result::httpVersion).isEqualTo("1.0")
    }

    @Test
    fun rtspTrafficDoesNotCauseErrors() {
        val result = underTest.parse("""10.244.4.1 - - [29/Aug/2025:23:03:58 +0000] "OPTIONS / RTSP/1.0" 400 150 "-" "-" 0 0.009 [] [] - - - - 9112aa373ede8d8babdcd43b550e3b87""")

        assertThat(result).isNotNull()
        assertThat(result!!::httpMethod).isEqualTo("OPTIONS")
        assertThat(result::requestedPath).isEqualTo("/")
        assertThat(result::httpVersion).isEqualTo("RTSP/1.0")
    }

}