package net.dankito.accesslog.source.parser.model

enum class KlogSeverity(val code: Char) {
    Fatal('F'),
    Error('E'),
    Warning('W'),
    Info('I'),
    ;


    companion object {
        val byCode = entries.associateBy(KlogSeverity::code)

        fun fromCode(code: Char): KlogSeverity? = byCode[code]
    }

}