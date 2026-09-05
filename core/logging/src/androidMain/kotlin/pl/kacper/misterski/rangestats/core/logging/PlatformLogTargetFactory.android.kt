package pl.kacper.misterski.rangestats.core.logging

actual fun createPlatformLogTarget(): LogTarget = AndroidLogTarget()
