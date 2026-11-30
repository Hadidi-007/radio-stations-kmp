package hadidi.radio.stations.core.network

/** Not a data class: its `toString()` must never print the key (logs, crash reports). */
class OpenApiConfig(val endpoint: String, val apiKey: String) {

    override fun toString(): String = "OpenApiConfig(endpoint=$endpoint, apiKey=****)"
}
