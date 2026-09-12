package pl.kacper.misterski.rangestats.core.logging.di

import org.koin.dsl.module
import pl.kacper.misterski.rangestats.core.logging.LogTarget
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.logging.LoggerImpl
import pl.kacper.misterski.rangestats.core.logging.createPlatformCrashLogTarget
import pl.kacper.misterski.rangestats.core.logging.createPlatformLogTarget

val loggingModule =
    module {
        single<LogTarget> { createPlatformLogTarget() }
        single<LogTarget> { createPlatformCrashLogTarget() }
        single<Logger> { LoggerImpl(logTargets = getAll()) }
    }
