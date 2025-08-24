package net.dankito.accesslog.source.parser

import net.dankito.accesslog.source.parser.model.KlogSeverity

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
    }


    /**
     * Does a quick check if line starts with `<I|W|E|F><4 digits> `.
     */
    open fun isProbablyKlogFormat(logLine: String): Boolean =
        logLine.length > 6 && KlogSeverity.fromCode(logLine[0]) != null
                && logLine[1].isDigit() && logLine[2].isDigit() && logLine[3].isDigit() && logLine[4].isDigit()
                && logLine[5].isWhitespace()

}