package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.datetime.Instant

/**
 * Parses log lines in `Combined Log Format`.
 * Combined Log Format is exactly the same as the `Common Log Format` (see e.g. [CommonLogFormatParser], with the
 * addition of two more fields: HTTP referer and User Agent.
 * ```
 * host ident authuser timestamp request-line status bytes referer userAgent
 * ```
 *
 * For web server specific documentation see e.g.
 * - Apache: [https://httpd.apache.org/docs/2.2/logs.html#combined](https://httpd.apache.org/docs/2.2/logs.html#combined)
 * - Nginx: [https://nginx.org/en/docs/http/ngx_http_log_module.html](https://nginx.org/en/docs/http/ngx_http_log_module.html)
 * - NCSA Common: [https://web.archive.org/web/20210224022111/http://publib.boulder.ibm.com/tividd/td/ITWSA/ITWSA_info45/en_US/HTML/guide/c-logs.html#combined](https://web.archive.org/web/20210224022111/http://publib.boulder.ibm.com/tividd/td/ITWSA/ITWSA_info45/en_US/HTML/guide/c-logs.html#combined)
 */
open class CombinedLogFormatParser(
    protected open val fieldParser: LogFieldParser = LogFieldParser.Default,
) : AccessLogParser {

    companion object {
        val CombinedLogFormatRegex = Regex(
            """^(?<remoteHost>(?:\d{1,3}\.){3}\d{1,3})\s+(?<ident>\S+)\s+(?<authuser>\S+)\s+\[(?<timestamp>[^\]]+)\]\s+"(?<requestLine>[^"]*)"\s+(?<status>\d{3})\s+(?<bytesSent>-|\d+)""" + // Common Log Format
                    """\s+"(?<referer>[^"]*)"\s+"(?<userAgent>[^"]*)"(?:\s+(?<remainder>.*))?""", // Combined Log Format extra fields
            RegexOption.MULTILINE
        )

        val Default = CombinedLogFormatParser()
    }


    protected val log by logger()


    override fun parse(logLine: String): AccessLogEntry? {
        val match = CombinedLogFormatRegex.find(logLine) ?: return null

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

            userAgent = fieldParser.nullIfMissing(groups["userAgent"]),
            httpReferer = fieldParser.nullIfMissing(groups["referer"]),

            basicAuthUsername = fieldParser.nullIfMissing(groups["authuser"]),
            ident = fieldParser.nullIfMissing(groups["ident"]),

            responseStatusCode = groups["status"]!!.value.toInt(),
            responseBodyBytes = fieldParser.nullIfMissing(groups["bytesSent"])?.toLong(),

            restOfLine = groups["remainder"]?.value,
            parsedLogLine = logLine,
        )

}