package net.codinux.accesslog.service.mapper

import jakarta.inject.Singleton
import net.codinux.accesslog.api.dto.AccessLogEntryFilter
import net.codinux.log.logger

@Singleton
class AccessLogFilterParser {

    companion object {
        private val FilterFieldsRegex = Regex("""([a-zA]+)(!)?=([A-Za-z0-9 .,/?%-]+);?""", RegexOption.MULTILINE)
    }


    private val log by logger()


    fun parse(filter: String): AccessLogEntryFilter {
        val matches = FilterFieldsRegex.findAll(filter).toList()

        if (matches.isEmpty()) {
            log.warn { "Found no matches in access log filter string '$filter'" }
            return AccessLogEntryFilter()
        }

        return mapMatches(matches)
    }

    private fun mapMatches(matches: List<MatchResult>): AccessLogEntryFilter {
        val ipsToMatch = mutableListOf<String>()
        val countriesToMatch = mutableListOf<String>()
        val citiesToMatch = mutableListOf<String>()
        val pathsToMatch = mutableListOf<String>()

        val excludedIps = mutableListOf<String>()
        val excludedCountries = mutableListOf<String>()
        val excludedCities = mutableListOf<String>()
        val excludedPaths = mutableListOf<String>()

        var userAgentFilter: String? = null
        var excludeUserAgentFilter: String? = null

        matches.forEach { match ->
            val category = match.groups[1]!!.value.trim()
            val exclude = match.groups[2]?.value == "!"
            val value = match.groups[3]!!.value

            when (category) {
                "ip" -> addMatch(exclude, value, ipsToMatch, excludedIps)
                "country" -> addMatch(exclude, value, countriesToMatch, excludedCountries)
                "city" -> addMatch(exclude, value, citiesToMatch, excludedCities)
                "path" -> addMatch(exclude, value, pathsToMatch, excludedPaths)
                "userAgent" -> {
                    if (exclude) { // actually we should check if value is already checked and emit a warning if value gets set another time
                        excludeUserAgentFilter = value
                    } else {
                        userAgentFilter = value
                    }
                }
            }
        }

        return AccessLogEntryFilter(0, 100,
            ipsToMatch, countriesToMatch, citiesToMatch, pathsToMatch,
            excludedIps, excludedCountries, excludedCities, excludedPaths,
            userAgentFilter, excludeUserAgentFilter
        )
    }

    private fun addMatch(exclude: Boolean, value: String, valuesToInclude: MutableList<String>, valuesToExclude: MutableList<String>) {
        val allValues = value.split(',').map { it.trim() }

        if (exclude) {
            valuesToExclude.addAll(allValues)
        } else {
            valuesToInclude.addAll(allValues)
        }
    }

}