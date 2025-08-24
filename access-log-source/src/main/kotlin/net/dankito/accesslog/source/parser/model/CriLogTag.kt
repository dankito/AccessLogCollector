package net.dankito.accesslog.source.parser.model

enum class CriLogTag(val code: String) {
    Unknown(""),

    Full("F"),

    Partial("P"),
    ;


    companion object {
        val byCode by lazy { entries.associateBy(CriLogTag::code) }

        fun getByCode(code: String): CriLogTag? =
            byCode[code]

        fun getByCodeOrUnknown(code: String): CriLogTag =
            getByCode(code) ?: Unknown
    }

}