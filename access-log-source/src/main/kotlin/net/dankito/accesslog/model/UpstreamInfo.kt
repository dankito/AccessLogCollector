package net.dankito.accesslog.model

import kotlin.time.Duration

data class UpstreamInfo(
    /**
     * The name of the upstream.
     * The format is `upstream-<namespace>-<service name>-<service port>`.
     *
     * Nginx Ingress: `$proxy_upstream_name`.
     */
    val upstreamName: String,

    /**
     * The name of the alternative upstream. Used when fallback upstream chosen.
     * The format is `upstream-<namespace>-<service name>-<service port>`.
     *
     * Nginx Ingress: `proxy_alternative_upstream_name`.
     */
    val alternativeUpstreamName: String? = null,

    /**
     * The IP address and port like `10.244.1.42:8080` or `[2001:db8::1]:8080`
     * (or the path to the domain socket like `unix:/var/run/backend.sock`) of the upstream server.
     * If several servers were contacted during request processing, their addresses are separated by commas like `10.244.1.42:8080, 10.244.2.15:8080`.
     *
     * Can be empty if the upstream responded via a cached result (e.g. proxy_cache), or if the connection
     * was made but no address was recorded (rare, mostly misconfig).
     *
     * Nginx Ingress: `$upstream_addr`
     */
    val upstreamAddress: String? = null,

    /**
     * Status code of the response obtained from the upstream server.
     *
     * Nginx Ingress: `$upstream_status`
     */
    val upstreamResponseStatusCode: Int? = null,

    /**
     * The length of the response obtained from the upstream server.
     *
     * Nginx Ingress: `$upstream_response_length`
     */
    val upstreamResponseBytes: Long? = null,

    /**
     * Time spent on receiving the response from the upstream server as seconds with millisecond resolution.
     *
     * Nginx Ingress: `$upstream_response_time`
     */
    val upstreamResponseDuration: Duration? = null,

    /**
     * Namespace of the ingress.
     * Only available for Nginx Ingress, parsed from [alternativeUpstreamName] or [upstreamName].
     *
     * Be aware that this is not very reliable as [upstreamName] separates namespace, serviceName and port by `-`,
     * as well was namespace name, service name and port name may contain `-`. So if there are more than 3 dashes
     * in upstreamName, we only can make an educated guess which parts belongs to namespace-, service- and port name.
     */
    val ingressNamespace: String? = null,

    /**
     * Name of the called Kubernetes service.
     * Only available for Nginx Ingress, parsed from [alternativeUpstreamName] or [upstreamName].
     *
     * Be aware that this is not very reliable as [upstreamName] separates namespace, serviceName and port by `-`,
     * as well was namespace name, service name and port name may contain `-`. So if there are more than 3 dashes
     * in upstreamName, we only can make an educated guess which parts belongs to namespace-, service- and port name.
     */
    val serviceName: String? = null,

    /**
     * Port of the called Kubernetes service. Either port number or port name.
     * Only available for Nginx Ingress, parsed from [alternativeUpstreamName] or [upstreamName].
     *
     * Be aware that this is not very reliable as [upstreamName] separates namespace, serviceName and port by `-`,
     * as well was namespace name, service name and port name may contain `-`. So if there are more than 3 dashes
     * in upstreamName, we only can make an educated guess which parts belongs to namespace-, service- and port name.
     */
    val servicePort: String? = null,
)
