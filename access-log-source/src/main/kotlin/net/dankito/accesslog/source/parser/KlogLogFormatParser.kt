package net.dankito.accesslog.source.parser

import net.dankito.accesslog.source.parser.model.KlogLogLine
import net.dankito.accesslog.source.parser.model.KlogSeverity
import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate
import net.dankito.datetime.LocalDateTime
import net.dankito.datetime.LocalTime

/**
 * The klog log line format is:
 * ```
 * <Severity><MMDD> <hh:mm:ss.uuuuuu> <PID> <file:line>] <message>
 * ```
 *
 * Where:
 * - **Severity**:
 *    - I = Info
 *    - W = Warning
 *    - E = Error
 *    - F = Fatal
 * - **MMDD**: Month and day (0824 = Aug 24).
 * - **hh:mm:ss.uuuuuu**: Time with microseconds.
 * - **PID**: Process/thread ID (here 8).
 * - **file:line**: Go source file and line number (main.go:107).
 * - **message**: Log text.
 *
 * Example:
 * ```
 * I0824 13:52:31.453360       8 main.go:107] starting NGINX process...
 * ```
 */
open class KlogLogFormatParser {

    companion object {
        val Default = KlogLogFormatParser()

        val KlogRegex = Regex("""^([IWEF])(\d{2})(\d{2}) (\d{2}):(\d{2}):(\d{2})\.(\d{1,6})\s+(\d{1,7}) ([\w.]+):(\d+)] (.+)$""", RegexOption.MULTILINE)
    }


    /**
     * Does a quick check if line starts with `<I|W|E|F><4 digits> `.
     */
    open fun isProbablyKlogFormat(logLine: String): Boolean =
        logLine.length > 6 && KlogSeverity.fromCode(logLine[0]) != null
                && logLine[1].isDigit() && logLine[2].isDigit() && logLine[3].isDigit() && logLine[4].isDigit()
                && logLine[5].isWhitespace()


    open fun parse(logLine: String): KlogLogLine? {
        if (isProbablyKlogFormat(logLine)) {
            val match = KlogRegex.matchEntire(logLine)
            if (match != null) {
                val severity = KlogSeverity.fromCode(match.groupValues[1][0])!!
                val timestamp = mapTimestamp(match)

                val threadId = match.groupValues[8].toInt()

                val file = match.groupValues[9]
                val line = match.groupValues[10].toInt()

                return KlogLogLine(severity, timestamp, threadId, file, line, match.groupValues[11])
            }
        }

        return null
    }

    protected open fun mapTimestamp(match: MatchResult): Instant {
        val time = LocalTime(match.groupValues[4].toInt(), match.groupValues[5].toInt(),
            match.groupValues[6].toInt(), match.groupValues[7].padStart(6, '0').toInt() * 1_000)

        return mapTimestamp(match.groupValues[2].toInt(), match.groupValues[3].toInt(), time)
    }

    protected open fun mapTimestamp(month: Int, day: Int, time: LocalTime): Instant {
        val today = LocalDate.today()
        val dateCandidate = LocalDate(today.year, month, day)

        val date = if (dateCandidate > today) {
            LocalDate(dateCandidate.year - 1, month, day)
        } else {
            dateCandidate
        }

        return LocalDateTime(date, time).toInstantAtUtc()
    }

}