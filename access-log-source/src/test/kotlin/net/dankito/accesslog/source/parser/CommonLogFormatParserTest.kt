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

class CommonLogFormatParserTest {

    private val underTest = CommonLogFormatParser()


    @Test
    fun parseWikipediaExample() {
        val result = underTest.parse("127.0.0.1 ident alice [01/May/2025:07:20:10 +0000] \"GET /index.html HTTP/1.1\" 200 9481")

        assertThat(result::successful).isTrue()
        assertThat(result::entry).isNotNull()

        val entry = result.entry!!
        assertThat(entry::clientIpOrDomain).isEqualTo("127.0.0.1")
        assertThat(entry::ident).isEqualTo("ident")
        assertThat(entry::basicAuthUsername).isEqualTo("alice")
        assertThat(entry::timestamp).isEqualTo(LocalDateTime(2025, Month.May, 1, 7, 20, 10).toInstantAtUtc())

        assertThat(entry::httpMethod).isEqualTo("GET")
        assertThat(entry::requestedPath).isEqualTo("/index.html")
        assertThat(entry::httpVersion).isEqualTo("1.1")

        assertThat(entry::responseStatusCode).isEqualTo(200)
        assertThat(entry::responseBodyBytes).isEqualTo(9481)

        assertThat(entry::restOfLine).isEqualTo(null)

        assertThat(result::parsedLogLine).isEqualTo("127.0.0.1 ident alice [01/May/2025:07:20:10 +0000] \"GET /index.html HTTP/1.1\" 200 9481")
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

        assertThat(entry::restOfLine).isEqualTo("\"-\" \"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.0.0 Safari/537.36,codinux Loki Client\" 353 0.009 [monitoring-loki-3100] [] 10.244.2.144:3100 6 0.008 200 457bee746f26354bc9fc4dbed3e1d680")

        assertThat(result::parsedLogLine).isEqualTo(TestData.NginxIngressAccessLog)
    }

}