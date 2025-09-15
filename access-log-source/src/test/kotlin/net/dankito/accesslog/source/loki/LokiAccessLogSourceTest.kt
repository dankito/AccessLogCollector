package net.dankito.accesslog.source.loki

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isTrue
import net.codinux.log.loki.client.dto.SortOrder
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.model.ParseLogLineResult
import net.dankito.accesslog.model.ParseLogLineResultErrorType
import net.dankito.accesslog.test.TestInstances
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.web.client.JavaHttpClientWebClient
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.test.Ignore
import kotlin.test.Test

@OptIn(ExperimentalAtomicApi::class)
class LokiAccessLogSourceTest {

    private val underTest = object : LokiAccessLogSource(TestInstances.lokiSourceConfig, JavaHttpClientWebClient()) {
        public override fun parseAccessLog(timestamp: Instant, message: String, context: LokiGetAccessLogContext): ParseLogLineResult {
            return super.parseAccessLog(timestamp, message, context)
        }
    }



    @Test
    fun filtersOutKlogLogLines() {
        val klogLogLine = "I0824 13:52:31.453360       8 main.go:107] \"successfully validated configuration, accepting\" ingress=\"monitoring/grafana\""

        val result = underTest.parseAccessLog(Instant.now(), klogLogLine, LokiGetAccessLogContext(SortOrder.Forward, Instant.now()))

        assertThat(result::successful).isFalse()
        assertThat(result::errorType).isEqualTo(ParseLogLineResultErrorType.IsKlogFormat)
    }

    @Test
    fun filtersOutKlogLogLinesInCriLogFormat() {
        val klogLogLineInCriLogFormat = "2025-08-24T13:52:31.453634788Z stderr F I0824 13:52:31.453360       8 main.go:107] \"successfully validated configuration, accepting\" ingress=\"monitoring/grafana\""

        val result = underTest.parseAccessLog(Instant.now(), klogLogLineInCriLogFormat, LokiGetAccessLogContext(SortOrder.Forward, Instant.now()))

        assertThat(result::successful).isFalse()
        assertThat(result::errorType).isEqualTo(ParseLogLineResultErrorType.IsKlogFormat)
    }


    @Ignore // takes very long, do not run as automated test
    @Test
    fun getAccessLogAsync_InitialRetrieval() {
        val result = underTest.getAccessLog(GetAccessLogOptions.Default)

        assertThat(result.accessLogEntries).isNotEmpty()
    }

    @Test
    fun getAccessLogAsync_ResumeFromLastRetrieval() {
        val fourHoursAgo = LocalDate.today().atStartOfDay().toInstantAtUtc().minusHours(4)

        val result = underTest.getAccessLog(GetAccessLogOptions(lastRetrievedEntryTimestamp = fourHoursAgo))

        assertThat(result.accessLogEntries).isNotEmpty()
        assertThat(result.accessLogEntries.none { it.timestamp < fourHoursAgo }).isTrue()
    }

}