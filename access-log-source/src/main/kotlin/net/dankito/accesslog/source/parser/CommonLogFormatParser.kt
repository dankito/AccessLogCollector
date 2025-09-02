package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.datetime.Instant

/**
 * Parses log lines in [Common Log Format](https://en.wikipedia.org/wiki/Common_Log_Format):
 * ```
 * host ident authuser timestamp request-line status bytes
 * ```
 *
 * For web server specific documentation see e.g.
 * - Apache: [https://httpd.apache.org/docs/2.2/logs.html#common](https://httpd.apache.org/docs/2.2/logs.html#common).
 */
open class CommonLogFormatParser(
    protected open val fieldParser: LogFieldParser = LogFieldParser.Default,
) : AccessLogParser {

    companion object {
        val CommonLogFormatRegex = Regex(
            """^(?<remoteHost>(?:\d{1,3}\.){3}\d{1,3})\s+(?<ident>\S+)\s+(?<authuser>\S+)\s+\[(?<timestamp>[^\]]+)\]\s+"(?<requestLine>[^"]*)"\s+(?<status>\d{3})\s+(?<bytesSent>-|\d+)(?:\s+(?<remainder>.*))?""",
            RegexOption.MULTILINE
        )

        val Default = CommonLogFormatParser()
    }


    protected val log by logger()


    override fun parse(logLine: String): AccessLogEntry? {
        val match = CommonLogFormatRegex.find(logLine) ?: return null

        val groups = match.groups

        val timestamp = fieldParser.parseCommonLogFormatLocalTime(groups["timestamp"]!!) ?: return null
        val (httpMethod, path, httpVersion) = fieldParser.parseRequestLine(groups["requestLine"]!!) ?: return null

        return mapAccessLogEntry(logLine, groups, timestamp, httpMethod, path, httpVersion)
    }

    protected open fun mapAccessLogEntry(logLine: String, groups: MatchGroupCollection, timestamp: Instant, httpMethod: String, path: String, httpVersion: String) =
        AccessLogEntry(
            timestamp = timestamp,
            clientIpOrDomain = groups["remoteHost"]!!.value,

            httpMethod = httpMethod,
            requestedPath = path,
            httpVersion = httpVersion,

            userAgent = null,
            httpReferer = null,

            basicAuthUsername = fieldParser.nullIfMissing(groups["authuser"]),
            ident = fieldParser.nullIfMissing(groups["ident"]),

            responseStatusCode = groups["status"]!!.value.toInt(),
            responseBodyBytes = fieldParser.nullIfMissing(groups["bytesSent"])?.toLong(),

            restOfLine = groups["remainder"]?.value,
            parsedLogLine = logLine,
        )

}