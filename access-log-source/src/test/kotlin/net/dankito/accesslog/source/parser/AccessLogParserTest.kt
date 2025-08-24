package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.datetime.LocalDateTime
import kotlin.test.Test

class AccessLogParserTest {

    companion object {
        private val accessLogLine = "123.45.67.89 - UserName [24/Aug/2025:13:57:13 +0000] \"GET /loki/internal/ready HTTP/1.1\" 200 6 \"-\" \"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.0.0 Safari/537.36,codinux Loki Client\" 353 0.009 [monitoring-loki-3100] [] 10.244.2.144:3100 6 0.008 200 457bee746f26354bc9fc4dbed3e1d680"
    }

    private val underTest = AccessLogParser()


    @Test
    fun parseAccessLogLine() {
        val result = underTest.parse(accessLogLine)

        assertAccessLogEntry(result)
    }


    private fun assertAccessLogEntry(result: AccessLogEntry?) {
        assertThat(result).isNotNull()

        assertThat(result!!.callerIpAddress).isEqualByComparingTo("123.45.67.89")
        assertThat(result.username).isEqualTo("UserName")
        assertThat(result.timestamp).isEqualTo(LocalDateTime(2025, 8, 24, 13, 57, 13).toInstantAtUtc())

        assertThat(result.path).isEqualTo("/loki/internal/ready")

        assertThat(result.statusCode).isEqualTo(200)
        assertThat(result.userAgent).isEqualTo("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.0.0 Safari/537.36,codinux Loki Client")
    }

}