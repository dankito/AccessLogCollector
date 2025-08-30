package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry

open class AccessLogParser(
    protected open val fieldParser: LogFieldParser = LogFieldParser.Default,
) {

    companion object {
        private val logRegex = Regex(
            """^([\d.]+) - (\S+) \[([^\]]+)] "(.*?) (.*?) (.*?)" (\d{3}) (\d+) "(.*?)" "(.*?)""""
        )

        val Default = AccessLogParser()
    }


    protected val log by logger()


    open fun parse(logLine: String): AccessLogEntry? {
        // TODO: for now we assume a fixed access log format, the Nginx default log_format - we will fix this in the future
        val match = logRegex.find(logLine) ?: return null
        val groups = match.groupValues

        val timestamp = fieldParser.parseCommonLogFormatLocalTime(groups[3]) ?: return null

        return AccessLogEntry(
            timestamp = timestamp,
            clientIpOrDomain = groups[1],

            httpMethod = groups[4],
            path = groups[5],
            httpVersion = groups[6].substringAfter("HTTP/"),

            userAgent = groups[10].takeUnless { it == "-" },
            httpReferer = groups[9].takeUnless { it == "-" },
            basicAuthUsername = groups[2].takeUnless { it == "-" },
            ident = null,

            responseStatusCode = groups[7].toInt(),
            responseBodyBytes = groups[8].toLong(),

            requestLength = null,
            requestDuration = null,

            requestId = null,
            hostName = null,

            upstream = null,

            restOfLine = null, // TODO
            parsedLogLine = logLine,
        )
    }

}