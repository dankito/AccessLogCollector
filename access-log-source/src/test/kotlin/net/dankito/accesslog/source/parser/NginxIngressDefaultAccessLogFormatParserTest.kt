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

        assertThat(result::upstream).isNull()
    }

    @Test
    fun rtspTrafficDoesNotCauseErrors() {
        val result = underTest.parse("""10.244.4.1 - - [29/Aug/2025:23:03:58 +0000] "OPTIONS / RTSP/1.0" 400 150 "-" "-" 0 0.009 [] [] - - - - 9112aa373ede8d8babdcd43b550e3b87""")

        assertThat(result).isNotNull()
        assertThat(result!!::httpMethod).isEqualTo("OPTIONS")
        assertThat(result::requestedPath).isEqualTo("/")
        assertThat(result::httpVersion).isEqualTo("RTSP/1.0")

        assertThat(result::upstream).isNull()
    }

    @Test
    fun filterOutNonHttpTraffic() {
        val result = underTest.parse("""10.244.4.0 - - [30/Aug/2025:08:43:40 +0000] "\x16\x03\x01\x00\xEE\x01\x00\x00\xEA\x03\x03i\x0E\x9E\x04h\x7F \xF1m\x8B\x92P\x88P\x04\xF1\xCB\xB2\x84\x98\xBE\xDDRj\x8E\xB5\xB9\xC4\x0E\x1AI@ g\x1D\x85\x90{\xC0\xE1\xBBe\xACz\xAB\x8B\xFFx\xB5+\xC5\xC6\xC8@\xD3\xF7\xCD\x9Bb\xA8<5\xF5p\xF2\x00&\xCC\xA8\xCC\xA9\xC0/\xC00\xC0+\xC0,\xC0\x13\xC0\x09\xC0\x14\xC0" 400 150 "-" "-" 0 5.000 [] [] - - - - 1992dc96b32fb69f88f96335761521fa""")

        assertThat(result).isNotNull()
        assertThat(result!!::httpMethod).isEqualTo("<INVALID>")
        assertThat(result::httpVersion).isEqualTo("<INVALID>")
        assertThat(result::requestedPath).isEqualTo("""\x16\x03\x01\x00\xEE\x01\x00\x00\xEA\x03\x03i\x0E\x9E\x04h\x7F \xF1m\x8B\x92P\x88P\x04\xF1\xCB\xB2\x84\x98\xBE\xDDRj\x8E\xB5\xB9\xC4\x0E\x1AI@ g\x1D\x85\x90{\xC0\xE1\xBBe\xACz\xAB\x8B\xFFx\xB5+\xC5\xC6\xC8@\xD3\xF7\xCD\x9Bb\xA8<5\xF5p\xF2\x00&\xCC\xA8\xCC\xA9\xC0/\xC00\xC0+\xC0,\xC0\x13\xC0\x09\xC0\x14\xC0""")

        assertThat(result::upstream).isNull()
    }

    @Test
    fun containsAdditionalHost() {
        val result = underTest.parse("""123.45.67.89 - - [01/Sep/2025:02:40:07 +0000]  "GET /party-events/articles?includePayWallArticles=false HTTP/2.0" 499 0  "https://apps.example.net/party-events/" "Mozilla/5.0 (X11; Linux x86_64; rv:141.0) Gecko/20100101 Firefox/141.0"  53 4.787  [apps-party-events-8080] [] 10.244.2.112:8080  0 4.787 - 19ed3fe991fcc0eaed99c16c88af3066 apps.example.net""")

        assertThat(result).isNotNull()
        assertThat(result!!::clientIpOrDomain).isEqualTo("123.45.67.89")

        assertThat(result::upstream).isNotNull()
        assertThat(result.upstream!!::ingressNamespace).isEqualTo("apps")
        assertThat(result.upstream::serviceName).isEqualTo("party-events")

        assertThat(result::requestedDomain).isEqualTo("apps.example.net")
    }

}