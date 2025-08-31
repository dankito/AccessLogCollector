package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import net.dankito.accesslog.test.TestData
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.Month
import kotlin.test.Test

class CombinedLogFormatParserTest {

    private val underTest = CombinedLogFormatParser()


    @Test
    fun parseApacheExample() {
        val result = underTest.parse("127.0.0.1 - frank [10/Oct/2000:13:55:36 -0700] \"GET /apache_pb.gif HTTP/1.0\" 200 2326 \"http://www.example.com/start.html\" \"Mozilla/4.08 [en] (Win98; I ;Nav)\"")

        assertThat(result).isNotNull()

        assertThat(result!!::clientIpOrDomain).isEqualTo("127.0.0.1")
        assertThat(result::ident).isNull()
        assertThat(result::basicAuthUsername).isEqualTo("frank")
        assertThat(result::timestamp).isEqualTo(LocalDateTime(2000, Month.October, 10, 20, 55, 36).toInstantAtUtc())

        assertThat(result::httpMethod).isEqualTo("GET")
        assertThat(result::requestedPath).isEqualTo("/apache_pb.gif")
        assertThat(result::httpVersion).isEqualTo("1.0")

        assertThat(result::responseStatusCode).isEqualTo(200)
        assertThat(result::responseBodyBytes).isEqualTo(2326)

        assertThat(result::httpReferer).isEqualTo("http://www.example.com/start.html")

        assertThat(result::restOfLine).isEqualTo(null)
        assertThat(result::parsedLogLine).isEqualTo("127.0.0.1 - frank [10/Oct/2000:13:55:36 -0700] \"GET /apache_pb.gif HTTP/1.0\" 200 2326 \"http://www.example.com/start.html\" \"Mozilla/4.08 [en] (Win98; I ;Nav)\"")
    }

    @Test
    fun parseNginxIngressAccessLog() {
        val result = underTest.parse(TestData.NginxIngressAccessLog)

        assertThat(result).isNotNull()

        assertThat(result!!::clientIpOrDomain).isEqualByComparingTo(TestData.NginxIngressAccessLogClientIp)
        assertThat(result::ident).isNull()
        assertThat(result::basicAuthUsername).isEqualTo(TestData.NginxIngressAccessLogBasicAuthUser)
        assertThat(result::timestamp).isEqualTo(TestData.NginxIngressAccessLogTimestamp)

        assertThat(result::httpMethod).isEqualTo(TestData.NginxIngressAccessLogHttpMethod)
        assertThat(result::requestedPath).isEqualTo(TestData.NginxIngressAccessLogPath)
        assertThat(result::httpVersion).isEqualTo(TestData.NginxIngressAccessLogHttpVersion)

        assertThat(result::responseStatusCode).isEqualTo(TestData.NginxIngressAccessLogHttpStatus)
        assertThat(result::responseBodyBytes).isEqualTo(TestData.NginxIngressAccessLogBytesSent)

        assertThat(result::httpReferer).isEqualTo(TestData.NginxIngressAccessLogHttpReferer)
        assertThat(result::userAgent).isEqualTo(TestData.NginxIngressAccessLogUserAgent)

        assertThat(result::restOfLine).isEqualTo("353 0.009 [monitoring-loki-3100] [] 10.244.2.144:3100 6 0.008 200 457bee746f26354bc9fc4dbed3e1d680")
        assertThat(result::parsedLogLine).isEqualTo(TestData.NginxIngressAccessLog)
    }

}