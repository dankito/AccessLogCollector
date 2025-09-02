package net.dankito.accesslog.model

enum class ParseLogLineResultErrorType {
    IsKlogFormat,

    DidNotMatchFormat,

    ParsingDateTimeFailed,

    ParsingRequestLineFailed,
}