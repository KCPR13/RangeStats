package pl.kacper.misterski.rangestats.core.data.datasource.appinfo

actual fun createAppInfoDataSource(): AppInfoDataSource = IosAppInfoDataSource()
