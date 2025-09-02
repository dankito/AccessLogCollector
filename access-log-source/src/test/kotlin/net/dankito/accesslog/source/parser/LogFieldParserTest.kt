package net.dankito.accesslog.source.parser

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class LogFieldParserTest {

    private val underTest = LogFieldParser()


    @Test
    fun decodeMultipleValuesForAKey() {
        val result = underTest.decodeQueryParameter("/party-events/page?location=Milla%2CStrom%2CSubstanz")

        assertThat(result).isEqualTo("/party-events/page?location=Milla,Strom,Substanz")
    }

    @Test
    fun decodeLogQL() {
        val result = underTest.decodeQueryParameter("/loki/api/v1/query_range?query=%7Bjob%3D%22podlogs%22%2C+namespace%3D%22ingress-nginx%22%7D+%21%7E+%60%5BIWEF%5D%5Cd%7B4%7D+%5Cd%5Cd%3A%5Cd%5Cd%3A%5Cd%5Cd%60&start=1756782046000000000&end=1756782178362725220&limit=5000&direction=forward")

        assertThat(result).isEqualTo("""/loki/api/v1/query_range?query={job="podlogs", namespace="ingress-nginx"} !~ `[IWEF]\d{4} \d\d:\d\d:\d\d`&start=1756782046000000000&end=1756782178362725220&limit=5000&direction=forward""")
    }


    @Test
    fun noQuery() {
        val result = underTest.decodeQueryParameter("196.251.70.234:80")

        assertThat(result).isEqualTo("196.251.70.234:80")
    }

    @Test
    fun invalidUrl() {
        val result = underTest.decodeQueryParameter("/cgi-bin/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/bin/sh")

        assertThat(result).isEqualTo("/cgi-bin/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/%%32%65%%32%65/bin/sh")
    }

    @Test
    fun invalidUrl2() {
        val result = underTest.decodeQueryParameter("/.git/config</pre>")

        assertThat(result).isEqualTo("/.git/config</pre>")
    }

}