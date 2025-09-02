package net.dankito.accesslog.source.parser

import net.dankito.accesslog.model.ParseLogLineResult

interface AccessLogParser {

    fun parse(logLine: String): ParseLogLineResult

}