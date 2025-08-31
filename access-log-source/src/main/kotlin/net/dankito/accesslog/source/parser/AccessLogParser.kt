package net.dankito.accesslog.source.parser

import net.dankito.accesslog.model.AccessLogEntry

interface AccessLogParser {

    fun parse(logLine: String): AccessLogEntry?

}