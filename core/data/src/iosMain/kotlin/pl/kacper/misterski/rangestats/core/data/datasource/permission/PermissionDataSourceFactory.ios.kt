package pl.kacper.misterski.rangestats.core.data.datasource.permission

actual fun createPermissionDataSource(): PermissionDataSource = IosPermissionDataSource()
