package net.dankito.accesslog.source.parser

import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.UpstreamInfo
import net.dankito.datetime.Instant
import kotlin.time.Duration.Companion.microseconds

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
    fieldParser: LogFieldParser = LogFieldParser.Default,
) : RegexBasedAccessLogParser(NginxIngressDefaultAccessLogFormatRegex, fieldParser) {

    companion object {
        val NginxIngressDefaultAccessLogFormatRegex = Regex("^${CombinedLogFormatParser.CombinedLogFormatFieldsRegex}" +
                    """\s+(?<requestLength>-|\d+)\s+(?<requestTime>-|\d+\.\d+)\s+\[(?<upstreamName>[^\]]*)\]\s+\[(?<alternativeUpstreamName>[^\]]*)\]\s+(?<upstreamAddress>-|\S+(?:,\s*\S+)*)""" +
                    """\s+(?<upstreamResponseLength>-|\d+(?:,\s*\d+)*)\s+(?<upstreamResponseTime>-|\d+(?:\.\d+)?(?:,\s*\d+(?:\.\d+)?)*)\s+(?<upstreamStatus>-|\d{3}(?:,\s*\d{3})*)\s+(?<requestId>\S+)(?:\s+(?<remainder>.*))?""",
            RegexOption.MULTILINE
        )

        private val DomainMatcherRegex = Regex("""(?=.{1,253}$)([a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]\.)+[a-z]{2,63}""")

        val Default = NginxIngressDefaultAccessLogFormatParser()
    }


    override fun mapAccessLogEntry(logLine: String, groups: MatchGroupCollection, timestamp: Instant, httpMethod: String, path: String, httpVersion: String): AccessLogEntry {
        val restOfLine = groups["remainder"]?.value

        return AccessLogEntry(
            timestamp = timestamp,
            clientIpOrDomain = groups["remoteHost"]!!.value,

            httpMethod = httpMethod,
            requestedPath = path,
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
            requestedDomain = checkIfDomainIsSpecified(restOfLine),

            upstream = parseUpstream(groups),

            restOfLine = restOfLine,
            parsedLogLine = logLine,
        )
    }

    protected open fun parseUpstream(groups: MatchGroupCollection): UpstreamInfo? {
        val upstreamName = cleanUpstreamName(groups["upstreamName"]!!.value)
        val alternativeUpstreamName = cleanUpstreamName(groups["alternativeUpstreamName"]!!.value)
        if (upstreamName == null && alternativeUpstreamName == null) {
            return null
        }

        val (namespace, serviceName, servicePort) = parseIngressAndService(alternativeUpstreamName ?: upstreamName ?: "")

        return UpstreamInfo(
            upstreamName = upstreamName ?: "", // should never happen that at this point upstreamName is null
            alternativeUpstreamName = alternativeUpstreamName,
            upstreamAddress = fieldParser.nullIfMissing(groups["upstreamAddress"]?.value),

            // in case of multiple upstreams, e.g. when first upstream failed and another one gets called,
            // there are multiple upstream addresses, -response status, code -response bytes and -response durations,
            // each separated by comma. We take the last value except for duration where we sum all single values
            upstreamResponseStatusCode = takeLastOfMultipleValues(groups["upstreamStatus"])?.toInt(),
            upstreamResponseBytes = takeLastOfMultipleValues(groups["upstreamResponseLength"])?.toLong(),
            upstreamResponseDuration = splitMultipleValues(groups["upstreamResponseTime"])
                ?.sumOf { fieldParser.parseDuration(it)?.inWholeMicroseconds ?: 0 }?.microseconds,

            ingressNamespace = namespace,
            serviceName = serviceName,
            servicePort = servicePort,
        )
    }

    protected open fun takeLastOfMultipleValues(group: MatchGroup?): String? =
        splitMultipleValues(group)?.lastOrNull()?.trim()

    protected open fun splitMultipleValues(group: MatchGroup?): List<String>? =
        fieldParser.nullIfMissing(group)?.split(',')

    /**
     * According to documentation upstream names start with `upstream-`. Never occurred in my environment,
     * but to be on the safe side, removing `upstream-` prefix if any.
     */
    protected open fun cleanUpstreamName(upstreamName: String): String? = upstreamName.takeUnless { it.isBlank() }?.let {
        if (upstreamName.lowercase().startsWith(("upstream-"))) {
            upstreamName.substring("upstream-".length)
        } else {
            upstreamName
        }
    }

    protected open fun parseIngressAndService(upstreamName: String): Triple<String?, String?, String?> {
        val port = upstreamName.substringAfterLast('-')

        val namespaceAndServiceName = upstreamName.substringBeforeLast('-')
        val countDashes = namespaceAndServiceName.count { it == '-' }

        return if (countDashes == 0) { // should never occur
            Triple(null, null, null)
        } else if (countDashes == 1) { // then it's obvious what is the namespace and what the servic name
            val (namespace, serviceName) = namespaceAndServiceName.split('-')
            Triple(namespace, serviceName, port)
        } else {
            // we got a little issue here: namespace as well service name may also contain '-', so we cannot say for sure
            // what is the namespace and what the service name. So make an educated guess what's the namespace:
            val knownNamespace = tryToGuessNamespaceName(namespaceAndServiceName)
            if (knownNamespace != null) {
                val serviceName = namespaceAndServiceName.substringAfter("${knownNamespace}-")
                Triple(knownNamespace, serviceName, port)
            } else {
                // otherwise we simply assume the first part is the namespace. Not very reliable
                val parts = namespaceAndServiceName.split('-')
                Triple(parts[0], parts.drop(1).joinToString("-"), port)
            }
        }
    }

    protected open fun tryToGuessNamespaceName(nsAndService: String): String? = when {
        nsAndService.startsWith("kube-") -> nsAndService.substring(0, nsAndService.indexOf('-', "kube-".length + 1))
        nsAndService.startsWith("kubernetes-") -> nsAndService.substring(0, nsAndService.indexOf('-', "kubernetes-".length + 1))
        nsAndService.startsWith("ingress-") -> nsAndService.substring(0, nsAndService.indexOf('-', "ingress-".length + 1))
        else -> {
            val parts = nsAndService.split('-')
            val secondPart = parts[1]
            // checks for common second parts, finds e.g. cert-manager, flux-system, postgres-operator, ...
            if (secondPart in setOf("system", "operator", "manager")) {
                parts.take(2).joinToString("-")
            } else {
                null
            }
        }
    }


    // actually a speciality of my access logs that add the called domain at end of access log line
    protected open fun checkIfDomainIsSpecified(restOfLine: String?): String? = restOfLine?.let {
        DomainMatcherRegex.find(restOfLine)?.value
    }

}