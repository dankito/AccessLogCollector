package net.dankito.accesslog.model

enum class ParseLogLineResultErrorType {
    DidNotMatchFormat,

    ParsingDateTimeFailed,

    ParsingRequestLineFailed,
}