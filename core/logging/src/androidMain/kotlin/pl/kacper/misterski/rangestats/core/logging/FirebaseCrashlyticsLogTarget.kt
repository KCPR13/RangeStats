package pl.kacper.misterski.rangestats.core.logging

import com.google.firebase.crashlytics.FirebaseCrashlytics

internal class FirebaseCrashlyticsLogTarget(
    private val crashlytics: FirebaseCrashlytics,
) : LogTarget {
    override fun write(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        if (throwable != null) {
            crashlytics.recordException(throwable)
        } else {
            crashlytics.log("[${level.name}] $tag: $message")
        }
    }
}
