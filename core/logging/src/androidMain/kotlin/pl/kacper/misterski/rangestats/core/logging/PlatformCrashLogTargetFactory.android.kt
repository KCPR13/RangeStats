package pl.kacper.misterski.rangestats.core.logging

import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics

actual fun createPlatformCrashLogTarget(): LogTarget = FirebaseCrashlyticsLogTarget(Firebase.crashlytics)
