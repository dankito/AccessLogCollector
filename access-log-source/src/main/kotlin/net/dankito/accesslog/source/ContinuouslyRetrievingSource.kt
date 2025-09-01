package net.dankito.accesslog.source

interface ContinuouslyRetrievingSource {

    fun stop(reason: String? = null)

}