package net.dankito.accesslog.source

import net.dankito.accesslog.model.AccessLogEntry
import net.dankito.accesslog.model.GetAccessLogOptions

interface AccessLogSourceWithContinuousRetrieval : AccessLogSource {

    fun getAccessLogsContinuously(options: GetAccessLogOptions, logsReceived: (List<AccessLogEntry>) -> Unit)

}