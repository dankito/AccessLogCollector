package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import net.dankito.accesslog.source.parser.model.ConsoleStream
import net.dankito.accesslog.source.parser.model.CriLogLine
import net.dankito.accesslog.source.parser.model.CriLogTag
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDateTime
import kotlin.test.Test

class CriLogFormatParserTest {

    companion object {
        private const val timestampIso = "2025-08-24T13:57:13.933840687Z"
        private val ExpectedTimestamp = LocalDateTime(2025, 8, 24, 13, 57, 13, 933840687).toInstantAtUtc()

        private const val message = "123.45.67.89 - Username [24/Aug/2025:13:57:13 +0000] \"GET /loki/api/v1/status/buildinfo HTTP/1.1\" 200 152 "
    }


    private val underTest = CriLogFormatParser.Default


    @Test
    fun stdout() {
        val result = underTest.parse("$timestampIso stdout F $message")

        assertCriLogLine(result, stream = ConsoleStream.StdOut)
    }

    @Test
    fun stderr() {
        val result = underTest.parse("$timestampIso stderr F $message")

        assertCriLogLine(result, stream = ConsoleStream.StdErr)
    }


    @Test
    fun logTag_Full() {
        val result = underTest.parse("$timestampIso stdout F $message")

        assertCriLogLine(result, tag = CriLogTag.Full)
    }

    @Test
    fun logTag_Partial() {
        val result = underTest.parse("$timestampIso stdout P $message")

        assertCriLogLine(result, tag = CriLogTag.Partial)
    }


    @Test
    fun timestampMissing() {
        val result = underTest.parse("stdout F $message")

        assertThat(result).isNull()
    }

    @Test
    fun streamMissing() {
        val result = underTest.parse("$timestampIso F $message")

        assertThat(result).isNull()
    }

    @Test
    fun logTagMissing() {
        val result = underTest.parse("$timestampIso stdout $message")

        assertThat(result).isNull()
    }


    @Test
    fun invalidTimestampFormat() {
        val result = underTest.parse("123456789 stdout F $message")

        assertThat(result).isNull()
    }


    private fun assertCriLogLine(result: CriLogLine?, timestamp: Instant = ExpectedTimestamp, stream: ConsoleStream = ConsoleStream.StdOut, tag: CriLogTag = CriLogTag.Full, message: String = Companion.message) {
        assertThat(result).isNotNull()

        assertThat(result!!.timestamp).isEqualTo(timestamp)
        assertThat(result.stream).isEqualTo(stream)
        assertThat(result.tag).isEqualTo(tag)
        assertThat(result.message).isEqualTo(message)
    }

}