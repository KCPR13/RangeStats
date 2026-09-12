package pl.kacper.misterski.rangestats.core.analytics

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics

actual fun createPlatformAnalyticsTracker(): AnalyticsTracker = FirebaseAnalyticsTracker(Firebase.analytics)
