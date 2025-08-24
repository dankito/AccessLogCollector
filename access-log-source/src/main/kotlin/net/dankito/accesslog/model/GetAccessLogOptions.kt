package net.dankito.accesslog.model

data class GetAccessLogOptions(
    val isInCriLogFormat: Boolean = false,
    val containsKlogLogLines: Boolean = false,
) {
    companion object {
        val Default = GetAccessLogOptions()
    }
}