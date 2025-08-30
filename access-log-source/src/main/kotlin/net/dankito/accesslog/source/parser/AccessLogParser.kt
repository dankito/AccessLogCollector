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

            callerIpAddress = groups[1],
            userAgent = groups[10].takeUnless { it == "-" },
            path = groups[5],
            statusCode = groups[7].toInt(),

            username = groups[2].takeUnless { it == "-" },
            upstream = null, // TODO
            bytesSent = groups[8].toLong(),
        )
    }

}