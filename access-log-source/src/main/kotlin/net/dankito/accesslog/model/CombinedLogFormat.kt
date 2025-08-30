package net.dankito.accesslog.model

import net.dankito.datetime.Instant

open class CombinedLogFormat(
    remoteHost: String,
    ident: String?,
    basicAuthUsername: String?,
    timestamp: Instant,

    httpMethod: String,
    path: String,
    httpVersion: String,

    httpStatusCode: Int,
    bytesSentToClient: Long?,

    /**
     * The "Referer" (sic) HTTP request header = The URL which linked the user to your site. (Optional)
     */
    val httpReferer: String?,
    /**
     * The User-Agent HTTP request header. This is the identifying information that the client browser reports about itself.
     */
    val userAgent: String?,

    restOfLine: String? = null,
    parsedLogLine: String,
) : CommonLogFormat(remoteHost, ident, basicAuthUsername, timestamp, httpMethod, path, httpVersion, httpStatusCode, bytesSentToClient, restOfLine, parsedLogLine)