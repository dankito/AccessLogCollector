package net.dankito.accesslog.source.loki

import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.dto.SortOrder
import net.dankito.accesslog.model.ParseLogLineResult
import net.dankito.accesslog.model.ParseLogLineResultErrorType
import net.dankito.accesslog.source.parser.model.CriLogLine
import net.dankito.datetime.Instant

data class LokiGetAccessLogContext(
    val direction: SortOrder,

    val startTimestamp: Instant,
    var lastRetrievedEntryTimestamp: Instant = startTimestamp,
    var endTimestamp: Instant = startTimestamp,

    val pageSize: Int = LokiClient.LimitMaxValue,

    var countRetrievedPages: Int = 0,
    var countRetrievedLogLines: Long = 0,
    var countSuccessfullyParsedLogLines: Long = 0,

    var countParsingCriLogFormatFailed: Long = 0,
    var countParsingCriLogFormatSucceeded: Long = 0,
    var countDetectedKlogLogLines: Long = 0,

    var countLinesNotMatchingLogFormat: Long = 0,
    var countParsingDateTimeFailed: Long = 0,
    var countParsingRequestLineFailed: Long = 0,

    var hasLoggedInvalidCriLogFormatDetected: Boolean = false,
) {
    fun recordCriLogFormatStat(criLogLine: CriLogLine?) {
        if (criLogLine == null) {
            countParsingCriLogFormatFailed++
        } else {
            countParsingCriLogFormatSucceeded++
        }
    }

    fun recordParsingAccessLogLineFailed(failedAccessLogParsing: List<ParseLogLineResult>) {
        failedAccessLogParsing.forEach { recordParsingAccessLogLineFailed(it) }
    }

    fun recordParsingAccessLogLineFailed(result: ParseLogLineResult) = when (result.errorType) {
        ParseLogLineResultErrorType.IsKlogFormat -> countDetectedKlogLogLines++
        ParseLogLineResultErrorType.DidNotMatchFormat -> countLinesNotMatchingLogFormat++
        ParseLogLineResultErrorType.ParsingDateTimeFailed -> countParsingDateTimeFailed++
        ParseLogLineResultErrorType.ParsingRequestLineFailed -> countParsingRequestLineFailed++
        else -> { }
    }
}