package net.dankito.accesslog.source.parser

import net.dankito.accesslog.source.parser.model.CriLogLine
import net.dankito.accesslog.source.parser.model.CriLogTag
import net.dankito.accesslog.source.parser.model.ConsoleStream
import net.dankito.datetime.Instant

/**
 * Parses the CRI (Container Runtime Interface) Log format as e.g. Kubernetes kubelet often prefixes log messages with:
 *
 * ```
 * The runtime should decorate each log entry with a RFC 3339Nano timestamp prefix, the stream type (i.e., "stdout" or "stderr"), the tags of the log entry, the log content that ends with a newline.
 *
 * The tags fields can support multiple tags, delimited by :. Currently, only one tag is defined in CRI to support multi-line log entries: partial or full. Partial (P) is used when a log entry is split into multiple lines by the runtime, and the entry has not ended yet. Full (F) indicates that the log entry is completed -- it is either a single-line entry, or this is the last line of the multiple-line entry.
 * ```
 *
 * Source:
 * [https://github.com/kubernetes/design-proposals-archive/blob/main/node/kubelet-cri-logging.md#proposed-solution](https://github.com/kubernetes/design-proposals-archive/blob/main/node/kubelet-cri-logging.md#proposed-solution)
 * [https://github.com/kubernetes/design-proposals-archive/blob/acc25e14ca83dfda4f66d8cb1f1b491f26e78ffe/node/kubelet-cri-logging.md#log-format](https://github.com/kubernetes/design-proposals-archive/blob/acc25e14ca83dfda4f66d8cb1f1b491f26e78ffe/node/kubelet-cri-logging.md#log-format)
 * under `Proposed solution` -> `Log format`
 */
open class CriLogFormatParser {

    companion object {
        private val validStreamValues = hashSetOf("stdout", "stderr")

        val Default = CriLogFormatParser()
    }


    /**
     * Parses a CRI log formatted line of format (see class comment):
     * `<Timestamp ISO string> <stdout|stderr> <F|P> <message>`
     *
     * It implements lenient parsing.
     * If log tag is not `F` or `P` we simply return `CriLogTag.Unknown` instead of failing. But it has to have a length of one character.
     *
     * It will never throw an exception. Returns null in case parsing the log line fails.
     * User has to decide if this indicates an error or not.
     */
    open fun parse(logLine: String): CriLogLine? {
        val parts = logLine.split(' ', limit = 4)

        // we decided to do a lenient mapping of CRI log tag, but at least it should have a length of one character
        if (parts.size == 4 && parts[1].lowercase() in validStreamValues && parts[2].length == 1) {
            val timestamp = Instant.parseOrNull(parts[0])

            if (timestamp != null) {
                return CriLogLine(timestamp, mapStream(parts[1]), CriLogTag.getByCodeOrUnknown(parts[2]), parts[3])
            }
        }

        return null
    }

    private fun mapStream(stream: String): ConsoleStream = when (stream.lowercase()) {
        "stderr" -> ConsoleStream.StdErr
        else -> ConsoleStream.StdOut
    }

}