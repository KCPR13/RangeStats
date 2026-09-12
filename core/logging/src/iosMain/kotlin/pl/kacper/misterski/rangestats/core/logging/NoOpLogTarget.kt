package pl.kacper.misterski.rangestats.core.logging

// TODO no real Firebase Crashlytics for iOS yet, replace with a real LogTarget once wired up
internal class NoOpLogTarget : LogTarget {
    override fun write(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = Unit
}
