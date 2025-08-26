package net.dankito.accesslog.source.loki

import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.dto.SortOrder

data class LokiGetAccessLogContext(
    val direction: SortOrder,
    val pageSize: Int = LokiClient.LimitMaxValue,

    var countRetrievedPages: Int = 0,
    var countRetrievedLogLines: Long = 0,

    var hasLoggedInvalidCriLogFormatDetected: Boolean = false,
)