package net.dankito.accesslog.model

data class ParseLogLineResult(
    val successful: Boolean,
    val parsedLogLine: String,
    val entry: AccessLogEntry?,
    val errorType: ParseLogLineResultErrorType?,
) {
    companion object {
        fun success(logLine: String, entry: AccessLogEntry) = ParseLogLineResult(true, logLine, entry, null)

        fun didNotMatchFormat(logLine: String) = ParseLogLineResult(false, logLine, null, ParseLogLineResultErrorType.DidNotMatchFormat)

        fun parsingDateTimeFailed(logLine: String) = ParseLogLineResult(false, logLine, null, ParseLogLineResultErrorType.ParsingDateTimeFailed)

        fun parsingRequestLineFailed(logLine: String) = ParseLogLineResult(false, logLine, null, ParseLogLineResultErrorType.ParsingRequestLineFailed)

        fun isKlogFormat(logLine: String) = ParseLogLineResult(false, logLine, null, ParseLogLineResultErrorType.IsKlogFormat)
    }
}