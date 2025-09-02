package net.codinux.accesslog.service.mapper

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

class AccessLogFilterParserTest {

    private val underTest = AccessLogFilterParser()


    @Test
    fun empty() {
        val result = underTest.parse("")

        assertThat(result::userAgentFilter).isNull()
    }


    @Test
    fun oneMatchingClause() {
        val result = underTest.parse("city=Munich")

        assertThat(result::citiesToMatch).containsExactly("Munich")
    }

    @Test
    fun oneExcludingClause() {
        val result = underTest.parse("city!=Munich")

        assertThat(result::excludedCities).containsExactly("Munich")
    }


    @Test
    fun valueContainsWhitespace() {
        val result = underTest.parse("city=New York,Hong Kong")

        assertThat(result::citiesToMatch).containsExactly("New York", "Hong Kong")
    }

    @Test
    fun valueContainsSlash() {
        val result = underTest.parse("path=/robots.txt")

        assertThat(result::pathsToMatch).containsExactly("/robots.txt")
    }


    @Test
    fun oneMatchingClauseWithMultipleValues() {
        val result = underTest.parse("city=Munich,Hamburg,London")

        assertThat(result::citiesToMatch).containsExactly("Munich", "Hamburg", "London")
    }


    @Test
    fun matchMultipleClauses() {
        val result = underTest.parse("city=Hamburg country=FR ip=1.2.3.4 city!=Munich country!=Luxembourg ip!=5.6.7.8 userAgent=bot userAgent!=Mozilla")

        assertThat(result::citiesToMatch).containsExactly("Hamburg")
        assertThat(result::countriesToMatch).containsExactly("FR")
        assertThat(result::ipsToMatch).containsExactly("1.2.3.4")

        assertThat(result::excludedCities).containsExactly("Munich")
        assertThat(result::excludedCountries).containsExactly("Luxembourg")
        assertThat(result::excludedIps).containsExactly("5.6.7.8")

        assertThat(result::userAgentFilter).isEqualTo("bot")
        assertThat(result::excludeUserAgentFilter).isEqualTo("Mozilla")
    }

}