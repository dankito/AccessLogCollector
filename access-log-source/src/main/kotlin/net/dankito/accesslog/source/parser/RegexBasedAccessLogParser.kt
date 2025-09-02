package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.ParseLogLineResult
import net.dankito.datetime.Instant

abstract class RegexBasedAccessLogParser(
    protected val regex: Regex,
    protected open val fieldParser: LogFieldParser = LogFieldParser.Default,
) : AccessLogParser {

    protected abstract fun mapAccessLogEntry(logLine: String, groups: MatchGroupCollection, timestamp: Instant, httpMethod: String, path: String, httpVersion: String): AccessLogEntry


    protected val log by logger()


    override fun parse(logLine: String): ParseLogLineResult {
        val match = regex.find(logLine) ?: return ParseLogLineResult.didNotMatchFormat(logLine)

        val groups = match.groups

        val timestamp = fieldParser.parseCommonLogFormatLocalTime(groups["timestamp"]!!) ?: return ParseLogLineResult.parsingDateTimeFailed(logLine)
        val (httpMethod, path, httpVersion) = fieldParser.parseRequestLine(groups["requestLine"]!!) ?: return ParseLogLineResult.parsingRequestLineFailed(logLine)

        return ParseLogLineResult.success(logLine, mapAccessLogEntry(logLine, groups, timestamp, httpMethod, path, httpVersion))
    }

}