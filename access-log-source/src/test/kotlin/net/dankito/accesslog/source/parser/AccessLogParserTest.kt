package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.test.TestData
import kotlin.test.Test

class AccessLogParserTest {

    private val underTest = AccessLogParser()


    @Test
    fun parseAccessLogLine() {
        val result = underTest.parse(TestData.NginxIngressAccessLog)

        assertAccessLogEntry(result)
    }


    private fun assertAccessLogEntry(result: AccessLogEntry?) {
        assertThat(result).isNotNull()

        assertThat(result!!::clientIpOrDomain).isEqualByComparingTo(TestData.NginxIngressAccessLogClientIp)
        assertThat(result::basicAuthUsername).isEqualTo(TestData.NginxIngressAccessLogBasicAuthUser)
        assertThat(result::timestamp).isEqualTo(TestData.NginxIngressAccessLogTimestamp)

        assertThat(result::path).isEqualTo(TestData.NginxIngressAccessLogPath)

        assertThat(result::responseStatusCode).isEqualTo(TestData.NginxIngressAccessLogHttpStatus)
        assertThat(result::userAgent).isEqualTo(TestData.NginxIngressAccessLogUserAgent)
    }

}