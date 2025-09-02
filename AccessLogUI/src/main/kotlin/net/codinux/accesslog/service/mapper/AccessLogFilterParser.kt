package net.codinux.accesslog.service.mapper

import jakarta.inject.Singleton
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.log.logger
import java.time.Instant

@Singleton
class AccessLogFilterParser {

    companion object {
        private val FilterFieldsRegex = Regex("""([a-zA]+)(!)?=([^=]+?)(?=(?:\s+[a-zA]*!?=|$))""", RegexOption.MULTILINE)
    }


    private val log by logger()


    fun parse(filter: String, page: Int? = null, pageSize: Int? = null, fromTime: Instant? = null): AccessLogEntryFilter {
        val matches = FilterFieldsRegex.findAll(filter).toList()

        if (matches.isEmpty()) {
            if (filter.contains("=")) { // an empty filter is of course allowed
                log.warn { "Found no matches in access log filter string '$filter'" }
            }
            return AccessLogEntryFilter(page ?: 0, pageSize ?: AccessLogEntryFilter.DefaultPageSize, fromTime)
        }

        return mapMatchesToAccessLogEntryFilter(matches, page, pageSize, fromTime)
    }

    private fun mapMatchesToAccessLogEntryFilter(matches: List<MatchResult>, page: Int?, pageSize: Int?, fromTime: Instant?): AccessLogEntryFilter {
        val (includes, excludes) = mapMatches(matches)

        return AccessLogEntryFilter(page ?: 0, pageSize ?: AccessLogEntryFilter.DefaultPageSize, fromTime,
            values("ip", includes), values("country", includes),
            values("city", includes), values("path", includes),
            values("ns", includes), values("svc", includes),
            values("domain", includes), values("as", includes),

            values("ip", excludes), values("country", excludes),
            values("city", excludes), values("path", excludes),
            values("ns", excludes), values("svc", excludes),
            values("domain", excludes), values("as", excludes),

            values("userAgent", includes).firstOrNull(), values("userAgent", excludes).firstOrNull()
        )
    }

    private fun values(category: String, values: Map<String, List<String>>): List<String> =
        values[category] ?: emptyList()

    private fun mapMatches(matches: List<MatchResult>): Pair<Map<String, List<String>>, Map<String, List<String>>> {
        val includes = mutableMapOf<String, MutableList<String>>()
        val excludes = mutableMapOf<String, MutableList<String>>()

        matches.forEach { match ->
            val category = match.groups[1]!!.value.trim()
            val exclude = match.groups[2]?.value == "!"
            val values = match.groups[3]!!.value.split(',').map { it.trim() }

            if (exclude) {
                excludes.getOrPut(category, ::mutableListOf).addAll(values)
            } else {
                includes.getOrPut(category, ::mutableListOf).addAll(values)
            }
        }

        return includes to excludes
    }

}