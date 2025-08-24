package net.dankito.accesslog.source.loki

import assertk.assertThat
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.test.TestInstances
import net.dankito.datetime.Instant
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.test.Test

@OptIn(ExperimentalAtomicApi::class)
class LokiAccessLogSourceTest {

    private val underTest = object : LokiAccessLogSource(TestInstances.lokiEndpoint) {
        public override fun mapToAccessLog(
            timestamp: Instant,
            message: String,
            labels: Map<String, String>,
            options: GetAccessLogOptions,
            hasLoggedInvalidCriLogFormatDetected: AtomicBoolean
        ): AccessLogEntry? {
            return super.mapToAccessLog(timestamp, message, labels, options, hasLoggedInvalidCriLogFormatDetected)
        }
    }



    @Test
    fun filtersOutKlogLogLines() {
        val klogLogLine = "I0824 13:52:31.453360       8 main.go:107] \"successfully validated configuration, accepting\" ingress=\"monitoring/grafana\""
        val options = GetAccessLogOptions(containsKlogLogLines = true)

        val result = underTest.mapToAccessLog(Instant.now(), klogLogLine, emptyMap(), options, AtomicBoolean(false))

        assertThat(result).isNull()
    }

    @Test
    fun filtersOutKlogLogLinesInCriLogFormat() {
        val klogLogLineInCriLogFormat = "2025-08-24T13:52:31.453634788Z stderr F I0824 13:52:31.453360       8 main.go:107] \"successfully validated configuration, accepting\" ingress=\"monitoring/grafana\""
        val options = GetAccessLogOptions(isInCriLogFormat = true, containsKlogLogLines = true)

        val result = underTest.mapToAccessLog(Instant.now(), klogLogLineInCriLogFormat, emptyMap(), options, AtomicBoolean(false))

        assertThat(result).isNull()
    }


    @Test
    fun getAccessLogAsync() {
        val result = underTest.getAccessLog(GetAccessLogOptions(true, true))

        assertThat(result).isNotEmpty()
    }

}