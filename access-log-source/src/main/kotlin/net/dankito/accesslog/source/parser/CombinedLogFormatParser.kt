package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.CombinedLogFormat

/**
 * Parses log lines in Combined Log Format.
 * Combined Log Format is exactly the same as the Common Log Format (see e.g. [CommonLogFormatParser], with the addition of two more fields.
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
) {

    companion object {
        val CombinedLogFormatRegex = Regex(
            """^(?<remoteHost>(?:\d{1,3}\.){3}\d{1,3})\s(?<ident>\S+)\s(?<authuser>\S+)\s\[(?<timestamp>[^\]]+)\]\s"(?<requestLine>[^"]*)"\s(?<status>\d{3})\s(?<bytesSent>-|\d+)""" + // Common Log Format
                    """\s"(?<referer>[^"]*)"\s"(?<userAgent>[^"]*)"(?:\s(?<remainder>.*))?""", // Combined Log Format extra fields
            RegexOption.MULTILINE
        )

        val Default = CombinedLogFormatParser()
    }


    protected val log by logger()


    open fun parse(logLine: String): CombinedLogFormat? {
        val match = CombinedLogFormatRegex.find(logLine) ?: return null

        val groups = match.groups

        val timestamp = fieldParser.parseCommonLogFormatLocalTime(groups["timestamp"]!!) ?: return null
        val (httpMethod, path, httpVersion) = fieldParser.parseRequestLine(groups["requestLine"]!!) ?: return null

        return CombinedLogFormat(
            clientIpOrDomain = groups["remoteHost"]!!.value,
            ident = fieldParser.nullIfMissing(groups["ident"]),
            basicAuthUsername = fieldParser.nullIfMissing(groups["authuser"]),
            timestamp = timestamp,
            httpMethod = httpMethod,
            path = path,
            httpVersion = httpVersion,
            responseStatusCode = groups["status"]!!.value.toInt(),
            responseBodyBytes = fieldParser.nullIfMissing(groups["bytesSent"])?.toLong(),
            httpReferer = fieldParser.nullIfMissing(groups["referer"]),
            userAgent = fieldParser.nullIfMissing(groups["userAgent"]),
            restOfLine = groups["remainder"]?.value,
            parsedLogLine = logLine,
        )
    }

}