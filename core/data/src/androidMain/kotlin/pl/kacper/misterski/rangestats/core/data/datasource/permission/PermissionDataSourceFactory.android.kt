package pl.kacper.misterski.rangestats.core.data.datasource.permission

import org.koin.mp.KoinPlatform

actual fun createPermissionDataSource(): PermissionDataSource =
    AndroidPermissionDataSource(
        context = KoinPlatform.getKoin().get(),
    )
