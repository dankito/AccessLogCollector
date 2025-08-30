package net.dankito.accesslog.source.parser

import net.codinux.log.logger
import net.dankito.accesslog.model.NginxIngressDefaultAccessLogFormatEntry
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


    open fun parse(logLine: String): NginxIngressDefaultAccessLogFormatEntry? {
        val match = NginxIngressDefaultAccessLogFormatRegex.find(logLine) ?: return null

        val groups = match.groups

        val timestamp = fieldParser.parseCommonLogFormatLocalTime(groups["timestamp"]!!) ?: return null
        val (httpMethod, path, httpVersion) = fieldParser.parseRequestLine(groups["requestLine"]!!) ?: return null

        return NginxIngressDefaultAccessLogFormatEntry(
            clientIpOrDomain = groups["remoteHost"]!!.value,
            basicAuthUsername = fieldParser.nullIfMissing(groups["authuser"]),
            timestamp = timestamp,

            httpMethod = httpMethod,
            path = path,
            httpVersion = httpVersion,

            responseStatusCode = groups["status"]!!.value.toInt(),
            responseBodyBytes = fieldParser.nullIfMissing(groups["bytesSent"])?.toLong(),
            httpReferer = fieldParser.nullIfMissing(groups["referer"]),
            userAgent = fieldParser.nullIfMissing(groups["userAgent"]),

            upstream = parseUpstream(groups),

            requestId = groups["requestId"]!!.value,

            restOfLine = groups["remainder"]?.value,
            parsedLogLine = logLine,
        )
    }

    private fun parseUpstream(groups: MatchGroupCollection) = UpstreamInfo(
        requestLength = fieldParser.nullIfMissing(groups["requestLength"])?.toLong(),
        requestDuration = fieldParser.parseDuration(groups["requestTime"]),

        upstreamName = groups["upstreamName"]!!.value,
        alternativeUpstreamName = groups["alternativeUpstreamName"]?.value?.takeUnless { it.isBlank() },
        upstreamAddress = groups["upstreamAddress"]?.value,
        upstreamResponseLength = fieldParser.nullIfMissing(groups["upstreamResponseLength"])?.toLong(),
        upstreamRequestDuration = fieldParser.parseDuration(groups["upstreamResponseTime"]),
        upstreamHttpStatusCode = fieldParser.nullIfMissing(groups["upstreamStatus"])?.toInt(),
    )

}