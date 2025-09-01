package net.dankito.accesslog.source

import net.dankito.accesslog.model.GetAccessLogEntriesResult
import net.dankito.accesslog.model.GetAccessLogOptions

interface AccessLogSourceWithContinuousRetrieval : AccessLogSource {

    fun getAccessLogsContinuously(options: GetAccessLogOptions, logsReceived: (GetAccessLogEntriesResult) -> Unit): ContinuouslyRetrievingSource?

}