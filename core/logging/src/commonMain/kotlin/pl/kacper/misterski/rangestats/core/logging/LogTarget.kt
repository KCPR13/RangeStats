package pl.kacper.misterski.rangestats.core.logging

interface LogTarget {
    fun write(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    )
}
