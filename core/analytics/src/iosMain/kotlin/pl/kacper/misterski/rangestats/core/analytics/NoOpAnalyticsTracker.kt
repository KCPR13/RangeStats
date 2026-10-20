package pl.kacper.misterski.rangestats.core.analytics

// TODO no real Firebase Analytics for iOS yet, replace with a real AnalyticsTracker once wired up
internal class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun logEvent(
        name: String,
        params: Map<String, Any>,
    ) = Unit
}
