package pl.kacper.misterski.rangestats.core.logging

import platform.Foundation.NSLog

internal class IosLogTarget : LogTarget {
    override fun write(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        val throwableSuffix = throwable?.let { "\n${it.stackTraceToString()}" }.orEmpty()
        NSLog("[${level.name}] $tag: $message$throwableSuffix")
    }
}
