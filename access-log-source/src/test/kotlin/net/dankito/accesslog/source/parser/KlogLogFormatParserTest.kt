package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import net.dankito.accesslog.source.parser.model.KlogSeverity
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime
import kotlin.test.Test

class KlogLogFormatParserTest {

    private val underTest = KlogLogFormatParser.Default


    @Test
    fun isProbablyKlogFormat_DoesNotStartWithSeverityCode() {
        val result = underTest.isProbablyKlogFormat("D0825 ")

        assertThat(result).isFalse()
    }

    @Test
    fun isProbablyKlogFormat_DoesNotHaveFourDigitsAfterSeverity() {
        val result = underTest.isProbablyKlogFormat("I825 ")

        assertThat(result).isFalse()
    }

    @Test
    fun isProbablyKlogFormat_DoesNotHaveWhitespaceAfterDate() {
        val result = underTest.isProbablyKlogFormat("I0825")

        assertThat(result).isFalse()
    }

    @Test
    fun isProbablyKlogFormat_ValidSeverityAndDate() {
        val result = underTest.isProbablyKlogFormat("I0825 0")

        assertThat(result).isTrue()
    }


    @Test
    fun parse() {
        val result = underTest.parse("I0824 13:52:31.453360       8 main.go:107] starting NGINX process...")

        assertThat(result).isNotNull()
        assertThat(result!!.severity).isEqualByComparingTo(KlogSeverity.Info)
        assertThat(result.threadId).isEqualByComparingTo(8)
        assertThat(result.file).isEqualTo("main.go")
        assertThat(result.line).isEqualTo(107)
        assertThat(result.message).isEqualTo("starting NGINX process...")

        val today = LocalDate.today()
        val year = if (LocalDate(today.year, 8, 24) <= today) today.year else today.year - 1
        assertThat(result.timestamp).isEqualTo(LocalDateTime(year, 8, 24, 13, 52, 31, 453_360_000).toInstantAtUtc())
    }

}