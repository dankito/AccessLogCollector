package net.dankito.accesslog.source.loki

import net.codinux.log.loki.client.LokiClient
import net.codinux.log.loki.client.dto.SortOrder
import net.dankito.datetime.Instant

data class LokiGetAccessLogContext(
    val direction: SortOrder,

    val startTimestamp: Instant,
    var lastRetrievedEntryTimestamp: Instant = startTimestamp,
    var endTimestamp: Instant = startTimestamp,

    val pageSize: Int = LokiClient.LimitMaxValue,

    var countRetrievedPages: Int = 0,
    var countRetrievedLogLines: Long = 0,

    var hasLoggedInvalidCriLogFormatDetected: Boolean = false,
)