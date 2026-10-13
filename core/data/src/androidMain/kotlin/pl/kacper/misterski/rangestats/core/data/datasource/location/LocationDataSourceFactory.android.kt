package pl.kacper.misterski.rangestats.core.data.datasource.location

import android.content.Context
import android.location.LocationManager
import org.koin.mp.KoinPlatform

actual fun createLocationDataSource(): LocationDataSource {
    val context: Context = KoinPlatform.getKoin().get()
    return AndroidLocationDataSource(
        context = context,
        locationManager = context.getSystemService(LocationManager::class.java),
    )
}
