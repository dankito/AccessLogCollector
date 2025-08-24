package net.dankito.accesslog.source.parser.model

import net.dankito.datetime.Instant

data class KlogLogLine(
    val severity: KlogSeverity,
    val timestamp: Instant,
    val threadId: Int,
    val file: String,
    val line: Int,
    val message: String
)