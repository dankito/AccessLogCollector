package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.UpstreamInfo

/**
 * Parses the Nginx Ingress default access log format
 * (see [https://kubernetes.github.io/ingress-nginx/user-guide/nginx-configuration/log-format/](https://kubernetes.github.io/ingress-nginx/user-guide/nginx-configuration/log-format/));
 * ```
 * log_format upstreaminfo
 *     '$remote_addr - $remote_user [$time_local] "$request" '
 *     '$status $body_bytes_sent "$http_referer" "$http_user_agent" '
 *     '$request_length $request_time [$proxy_upstream_name] [$proxy_alternative_upstream_name] $upstream_addr '
 *     '$upstream_response_length $upstream_response_time $upstream_status $req_id';
 * ```
 */
open class NginxIngressDefaultAccessLogFormatParser(
    protected open val fieldParser: LogFieldParser = LogFieldParser.Default,
) {

    companion object {
        val NginxIngressDefaultAccessLogFormatRegex = Regex(
            """^(?<remoteHost>(?:\d{1,3}\.){3}\d{1,3})\s(?<ident>\S+)\s(?<authuser>\S+)\s\[(?<timestamp>[^\]]+)\]\s"(?<requestLine>[^"]*)"\s(?<status>\d{3})\s(?<bytesSent>\d+|-)""" + // Common Log Format
                    """\s"(?<referer>[^"]*)"\s"(?<userAgent>[^"]*)"""" + // Combined Log Format extra fields
                    """\s(?<requestLength>\d+|-)\s(?<requestTime>-|\d+\.\d+)\s\[(?<upstreamName>[^\]]+)\]\s\[(?<alternativeUpstreamName>[^\]]*)\]\s(?<upstreamAddress>(?:\d{1,3}\.){3}\d{1,3}:\d+)""" +
                    """\s(?<upstreamResponseLength>-|\d+)\s(?<upstreamResponseTime>-|\d+\.\d+)\s(?<upstreamStatus>\d{3})\s(?<requestId>\S+)(?:\s(?<remainder>.*))?""",
            RegexOption.MULTILINE
        )

        val Default = NginxIngressDefaultAccessLogFormatParser()
    }


    protected val log by logger()


    open fun parse(logLine: String): AccessLogEntry? {
        val match = NginxIngressDefaultAccessLogFormatRegex.find(logLine) ?: return null

        val groups = match.groups

        val timestamp = fieldParser.parseCommonLogFormatLocalTime(groups["timestamp"]!!) ?: return null
        val (httpMethod, path, httpVersion) = fieldParser.parseRequestLine(groups["requestLine"]!!) ?: return null

        return AccessLogEntry(
            timestamp = timestamp,
            clientIpOrDomain = groups["remoteHost"]!!.value,

            httpMethod = httpMethod,
            path = path,
            httpVersion = httpVersion,

            userAgent = fieldParser.nullIfMissing(groups["userAgent"]),
            httpReferer = fieldParser.nullIfMissing(groups["referer"]),

            basicAuthUsername = fieldParser.nullIfMissing(groups["authuser"]),
            ident = null,

            responseStatusCode = groups["status"]!!.value.toInt(),
            responseBodyBytes = fieldParser.nullIfMissing(groups["bytesSent"])?.toLong(),

            requestLength = groups["requestLength"]!!.value.toLong(),
            requestDuration = fieldParser.parseDuration(groups["requestTime"])!!,

            requestId = groups["requestId"]!!.value,
            hostName = null,

            upstream = parseUpstream(groups),

            restOfLine = groups["remainder"]?.value,
            parsedLogLine = logLine,
        )
    }

    protected open fun parseUpstream(groups: MatchGroupCollection): UpstreamInfo {
        val upstreamName = cleanUpstreamName(groups["upstreamName"]!!.value)
        val alternativeUpstreamName = groups["alternativeUpstreamName"]?.value?.takeUnless { it.isBlank() }?.let {
            cleanUpstreamName(it)
        }

        return UpstreamInfo(
            upstreamName = upstreamName,
            alternativeUpstreamName = alternativeUpstreamName,
            upstreamAddress = groups["upstreamAddress"]?.value?.takeUnless { it.isBlank() },

            upstreamResponseBytes = fieldParser.nullIfMissing(groups["upstreamResponseLength"])?.toLong(),
            upstreamResponseDuration = fieldParser.parseDuration(groups["upstreamResponseTime"]),
            upstreamHttpStatusCode = fieldParser.nullIfMissing(groups["upstreamStatus"])?.toInt(),
        )
    }

    /**
     * According to documentation upstream names start with `upstream-`. Never occurred in my environment,
     * but to be on the safe side, removing `upstream-` prefix if any.
     */
    protected open fun cleanUpstreamName(upstreamName: String): String =
        if (upstreamName.lowercase().startsWith(("upstream-"))) {
            upstreamName.substring("upstream-".length)
        } else {
            upstreamName
        }

}