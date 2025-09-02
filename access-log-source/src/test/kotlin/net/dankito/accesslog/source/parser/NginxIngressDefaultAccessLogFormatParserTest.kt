package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import net.dankito.accesslog.test.TestData
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class NginxIngressDefaultAccessLogFormatParserTest {

    private val underTest = NginxIngressDefaultAccessLogFormatParser()


    @Test
    fun parseNginxIngressAccessLog() {
        val result = underTest.parse(TestData.NginxIngressAccessLog)

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::clientIpOrDomain).isEqualByComparingTo(TestData.NginxIngressAccessLogClientIp)
        assertThat(entry::basicAuthUsername).isEqualTo(TestData.NginxIngressAccessLogBasicAuthUser)
        assertThat(entry::timestamp).isEqualTo(TestData.NginxIngressAccessLogTimestamp)

        assertThat(entry::httpMethod).isEqualTo(TestData.NginxIngressAccessLogHttpMethod)
        assertThat(entry::requestedPath).isEqualTo(TestData.NginxIngressAccessLogPath)
        assertThat(entry::httpVersion).isEqualTo(TestData.NginxIngressAccessLogHttpVersion)

        assertThat(entry::responseStatusCode).isEqualTo(TestData.NginxIngressAccessLogHttpStatus)
        assertThat(entry::responseBodyBytes).isEqualTo(TestData.NginxIngressAccessLogBytesSent)

        assertThat(entry::httpReferer).isEqualTo(TestData.NginxIngressAccessLogHttpReferer)
        assertThat(entry::userAgent).isEqualTo(TestData.NginxIngressAccessLogUserAgent)

        assertThat(entry::requestLength).isEqualTo(353)
        assertThat(entry::requestDuration).isEqualTo(9.milliseconds)

        assertThat(entry::upstream).isNotNull()
        assertThat(entry.upstream!!::upstreamName).isEqualTo("monitoring-loki-3100")
        assertThat(entry.upstream::alternativeUpstreamName).isNull()
        assertThat(entry.upstream::upstreamAddress).isEqualTo("10.244.2.144:3100")
        assertThat(entry.upstream::upstreamResponseBytes).isEqualTo(6)
        assertThat(entry.upstream::upstreamResponseDuration).isEqualTo(8.milliseconds)
        assertThat(entry.upstream::upstreamResponseStatusCode).isEqualTo(200)

        assertThat(entry.upstream::ingressNamespace).isEqualTo("monitoring")
        assertThat(entry.upstream::serviceName).isEqualTo("loki")
        assertThat(entry.upstream::servicePort).isEqualTo("3100")

        assertThat(entry::requestId).isEqualTo("457bee746f26354bc9fc4dbed3e1d680")

        assertThat(entry.restOfLine).isNull()

        assertThat(result::parsedLogLine).isEqualTo(TestData.NginxIngressAccessLog)
    }


    @Test
    fun requestWithoutUpstreamDoesNotCauseErrors() {
        val result = underTest.parse("""10.244.4.1 - - [29/Aug/2025:23:03:58 +0000] "OPTIONS / HTTP/1.0" 400 150 "-" "-" 0 0.009 [] [] - - - - 9112aa373ede8d8babdcd43b550e3b87""")

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::httpMethod).isEqualTo("OPTIONS")
        assertThat(entry::requestedPath).isEqualTo("/")
        assertThat(entry::httpVersion).isEqualTo("1.0")

        assertThat(entry::upstream).isNull()
    }

    @Test
    fun rtspTrafficDoesNotCauseErrors() {
        val result = underTest.parse("""10.244.4.1 - - [29/Aug/2025:23:03:58 +0000] "OPTIONS / RTSP/1.0" 400 150 "-" "-" 0 0.009 [] [] - - - - 9112aa373ede8d8babdcd43b550e3b87""")

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::httpMethod).isEqualTo("OPTIONS")
        assertThat(entry::requestedPath).isEqualTo("/")
        assertThat(entry::httpVersion).isEqualTo("RTSP/1.0")

        assertThat(entry::upstream).isNull()
    }

    @Test
    fun filterOutNonHttpTraffic() {
        val result = underTest.parse("""10.244.4.0 - - [30/Aug/2025:08:43:40 +0000] "\x16\x03\x01\x00\xEE\x01\x00\x00\xEA\x03\x03i\x0E\x9E\x04h\x7F \xF1m\x8B\x92P\x88P\x04\xF1\xCB\xB2\x84\x98\xBE\xDDRj\x8E\xB5\xB9\xC4\x0E\x1AI@ g\x1D\x85\x90{\xC0\xE1\xBBe\xACz\xAB\x8B\xFFx\xB5+\xC5\xC6\xC8@\xD3\xF7\xCD\x9Bb\xA8<5\xF5p\xF2\x00&\xCC\xA8\xCC\xA9\xC0/\xC00\xC0+\xC0,\xC0\x13\xC0\x09\xC0\x14\xC0" 400 150 "-" "-" 0 5.000 [] [] - - - - 1992dc96b32fb69f88f96335761521fa""")

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::httpMethod).isEqualTo("<INVALID>")
        assertThat(entry::httpVersion).isEqualTo("<INVALID>")
        assertThat(entry::requestedPath).isEqualTo("""\x16\x03\x01\x00\xEE\x01\x00\x00\xEA\x03\x03i\x0E\x9E\x04h\x7F \xF1m\x8B\x92P\x88P\x04\xF1\xCB\xB2\x84\x98\xBE\xDDRj\x8E\xB5\xB9\xC4\x0E\x1AI@ g\x1D\x85\x90{\xC0\xE1\xBBe\xACz\xAB\x8B\xFFx\xB5+\xC5\xC6\xC8@\xD3\xF7\xCD\x9Bb\xA8<5\xF5p\xF2\x00&\xCC\xA8\xCC\xA9\xC0/\xC00\xC0+\xC0,\xC0\x13\xC0\x09\xC0\x14\xC0""")

        assertThat(entry::upstream).isNull()
    }

    @Test
    fun containsAdditionalHost() {
        val result = underTest.parse("""123.45.67.89 - - [01/Sep/2025:02:40:07 +0000]  "GET /party-events/articles?includePayWallArticles=false HTTP/2.0" 499 0  "https://apps.example.net/party-events/" "Mozilla/5.0 (X11; Linux x86_64; rv:141.0) Gecko/20100101 Firefox/141.0"  53 4.787  [apps-party-events-8080] [] 10.244.2.112:8080  0 4.787 - 19ed3fe991fcc0eaed99c16c88af3066 apps.example.net""")

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::clientIpOrDomain).isEqualTo("123.45.67.89")

        assertThat(entry::upstream).isNotNull()
        assertThat(entry.upstream!!::ingressNamespace).isEqualTo("apps")
        assertThat(entry.upstream::serviceName).isEqualTo("party-events")

        assertThat(entry::requestedDomain).isEqualTo("apps.example.net")
    }

}