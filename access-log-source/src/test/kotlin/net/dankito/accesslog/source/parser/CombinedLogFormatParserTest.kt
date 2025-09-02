package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import net.dankito.accesslog.test.TestData
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.Month
import kotlin.test.Test

class CombinedLogFormatParserTest {

    private val underTest = CombinedLogFormatParser()


    @Test
    fun parseApacheExample() {
        val result = underTest.parse("127.0.0.1 - frank [10/Oct/2000:13:55:36 -0700] \"GET /apache_pb.gif HTTP/1.0\" 200 2326 \"http://www.example.com/start.html\" \"Mozilla/4.08 [en] (Win98; I ;Nav)\"")

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::clientIpOrDomain).isEqualTo("127.0.0.1")
        assertThat(entry::ident).isNull()
        assertThat(entry::basicAuthUsername).isEqualTo("frank")
        assertThat(entry::timestamp).isEqualTo(LocalDateTime(2000, Month.October, 10, 20, 55, 36).toInstantAtUtc())

        assertThat(entry::httpMethod).isEqualTo("GET")
        assertThat(entry::requestedPath).isEqualTo("/apache_pb.gif")
        assertThat(entry::httpVersion).isEqualTo("1.0")

        assertThat(entry::responseStatusCode).isEqualTo(200)
        assertThat(entry::responseBodyBytes).isEqualTo(2326)

        assertThat(entry::httpReferer).isEqualTo("http://www.example.com/start.html")

        assertThat(entry::restOfLine).isEqualTo(null)

        assertThat(result::parsedLogLine).isEqualTo("127.0.0.1 - frank [10/Oct/2000:13:55:36 -0700] \"GET /apache_pb.gif HTTP/1.0\" 200 2326 \"http://www.example.com/start.html\" \"Mozilla/4.08 [en] (Win98; I ;Nav)\"")
    }

    @Test
    fun parseNginxIngressAccessLog() {
        val result = underTest.parse(TestData.NginxIngressAccessLog)

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::clientIpOrDomain).isEqualByComparingTo(TestData.NginxIngressAccessLogClientIp)
        assertThat(entry::ident).isNull()
        assertThat(entry::basicAuthUsername).isEqualTo(TestData.NginxIngressAccessLogBasicAuthUser)
        assertThat(entry::timestamp).isEqualTo(TestData.NginxIngressAccessLogTimestamp)

        assertThat(entry::httpMethod).isEqualTo(TestData.NginxIngressAccessLogHttpMethod)
        assertThat(entry::requestedPath).isEqualTo(TestData.NginxIngressAccessLogPath)
        assertThat(entry::httpVersion).isEqualTo(TestData.NginxIngressAccessLogHttpVersion)

        assertThat(entry::responseStatusCode).isEqualTo(TestData.NginxIngressAccessLogHttpStatus)
        assertThat(entry::responseBodyBytes).isEqualTo(TestData.NginxIngressAccessLogBytesSent)

        assertThat(entry::httpReferer).isEqualTo(TestData.NginxIngressAccessLogHttpReferer)
        assertThat(entry::userAgent).isEqualTo(TestData.NginxIngressAccessLogUserAgent)

        assertThat(entry::restOfLine).isEqualTo("353 0.009 [monitoring-loki-3100] [] 10.244.2.144:3100 6 0.008 200 457bee746f26354bc9fc4dbed3e1d680")

        assertThat(result::parsedLogLine).isEqualTo(TestData.NginxIngressAccessLog)
    }

}