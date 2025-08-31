package net.dankito.accesslog.source.loki

import assertk.assertThat
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import assertk.assertions.isTrue
import net.codinux.log.loki.client.dto.SortOrder
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions
import net.dankito.accesslog.test.TestInstances
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.test.Test

@OptIn(ExperimentalAtomicApi::class)
class LokiAccessLogSourceTest {

    private val underTest = object : LokiAccessLogSource(TestInstances.lokiSourceConfig) {
        public override fun mapToAccessLog(timestamp: Instant, message: String, options: GetAccessLogOptions, context: LokiGetAccessLogContext): AccessLogEntry? {
            return super.mapToAccessLog(timestamp, message, options, context)
        }
    }



    @Test
    fun filtersOutKlogLogLines() {
        val klogLogLine = "I0824 13:52:31.453360       8 main.go:107] \"successfully validated configuration, accepting\" ingress=\"monitoring/grafana\""
        val options = GetAccessLogOptions(containsKlogLogLines = true)

        val result = underTest.mapToAccessLog(Instant.now(), klogLogLine, options, LokiGetAccessLogContext(SortOrder.Forward, Instant.now()))

        assertThat(result).isNull()
    }

    @Test
    fun filtersOutKlogLogLinesInCriLogFormat() {
        val klogLogLineInCriLogFormat = "2025-08-24T13:52:31.453634788Z stderr F I0824 13:52:31.453360       8 main.go:107] \"successfully validated configuration, accepting\" ingress=\"monitoring/grafana\""
        val options = GetAccessLogOptions(isInCriLogFormat = true, containsKlogLogLines = true)

        val result = underTest.mapToAccessLog(Instant.now(), klogLogLineInCriLogFormat, options, LokiGetAccessLogContext(SortOrder.Forward, Instant.now()))

        assertThat(result).isNull()
    }


    @Test
    fun getAccessLogAsync_InitialRetrieval() {
        val result = underTest.getAccessLog(GetAccessLogOptions(true, true))

        assertThat(result.accessLogEntries).isNotEmpty()
    }

    @Test
    fun getAccessLogAsync_ResumeFromLastRetrieval() {
        val fourHoursAgo = LocalDate.today().atStartOfDay().toInstantAtUtc().minusHours(4)

        val result = underTest.getAccessLog(GetAccessLogOptions(true, true, lastRetrievedEntryTimestamp = fourHoursAgo))

        assertThat(result.accessLogEntries).isNotEmpty()
        assertThat(result.accessLogEntries.none { it.timestamp < fourHoursAgo }).isTrue()
    }

}