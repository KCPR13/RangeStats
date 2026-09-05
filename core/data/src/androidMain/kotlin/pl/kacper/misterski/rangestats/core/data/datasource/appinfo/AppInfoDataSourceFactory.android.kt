package pl.kacper.misterski.rangestats.core.data.datasource.appinfo

import org.koin.mp.KoinPlatform

actual fun createAppInfoDataSource(): AppInfoDataSource =
    AndroidAppInfoDataSource(
        context = KoinPlatform.getKoin().get(),
    )
