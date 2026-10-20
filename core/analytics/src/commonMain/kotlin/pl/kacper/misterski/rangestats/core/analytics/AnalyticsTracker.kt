package pl.kacper.misterski.rangestats.core.analytics

interface AnalyticsTracker {
    fun logEvent(
        name: String,
        params: Map<String, Any> = emptyMap(),
    )
}
