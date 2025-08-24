package net.dankito.accesslog.source.parser.model

import net.dankito.datetime.Instant

data class CriLogLine(
    val timestamp: Instant,
    val stream: ConsoleStream,
    val tag: CriLogTag, // can theoretically be a list of tags, but currently only mutual exclusive "Full" and "Partial" are defined
    val message: String,
)