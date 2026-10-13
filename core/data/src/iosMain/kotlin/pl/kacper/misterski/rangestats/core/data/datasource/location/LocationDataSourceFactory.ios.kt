package pl.kacper.misterski.rangestats.core.data.datasource.location

actual fun createLocationDataSource(): LocationDataSource = IosLocationDataSource()
