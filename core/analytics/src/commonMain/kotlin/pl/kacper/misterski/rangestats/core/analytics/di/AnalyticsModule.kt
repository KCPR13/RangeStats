package pl.kacper.misterski.rangestats.core.analytics.di

import org.koin.dsl.module
import pl.kacper.misterski.rangestats.core.analytics.AnalyticsTracker
import pl.kacper.misterski.rangestats.core.analytics.createPlatformAnalyticsTracker

val analyticsModule =
    module {
        single<AnalyticsTracker> { createPlatformAnalyticsTracker() }
    }
