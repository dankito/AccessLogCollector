package net.dankito.accesslog.model

data class GetAccessLogOptions(
    val isInCriLogFormat: Boolean = false,
) {
    companion object {
        val Default = GetAccessLogOptions()
    }
}