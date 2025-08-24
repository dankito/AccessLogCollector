package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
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

}