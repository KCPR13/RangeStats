package pl.kacper.misterski.rangestats.core.data.datasource.location

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLLocationAccuracyHundredMeters
import platform.Foundation.NSError
import platform.darwin.NSObject
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.coroutines.resume

internal class IosLocationDataSource : LocationDataSource {
    private var activeManager: CLLocationManager? = null
    private var activeDelegate: CLLocationManagerDelegateProtocol? = null

    override suspend fun getCurrentLocation(): Coordinates? =
        withContext(Dispatchers.Main) {
            val manager = CLLocationManager()
            freshCachedLocation(manager)?.toCoordinates()
                ?: withTimeoutOrNull(LOCATION_TIMEOUT_MS) { requestSingleLocation(manager) }
        }

    private fun freshCachedLocation(manager: CLLocationManager): CLLocation? {
        val location = manager.location ?: return null
        val ageSeconds = -location.timestamp.timeIntervalSinceNow
        return location.takeIf { ageSeconds <= MAX_CACHED_AGE_SECONDS }
    }

    private suspend fun requestSingleLocation(manager: CLLocationManager): Coordinates? =
        suspendCancellableCoroutine { continuation ->
            val delegate =
                object : NSObject(), CLLocationManagerDelegateProtocol {
                    override fun locationManager(
                        manager: CLLocationManager,
                        didUpdateLocations: List<*>,
                    ) {
                        val location = didUpdateLocations.lastOrNull() as? CLLocation
                        release()
                        if (continuation.isActive) continuation.resume(location?.toCoordinates())
                    }

                    override fun locationManager(
                        manager: CLLocationManager,
                        didFailWithError: NSError,
                    ) {
                        release()
                        if (continuation.isActive) continuation.resume(null)
                    }
                }
            activeManager = manager
            activeDelegate = delegate
            manager.delegate = delegate
            manager.desiredAccuracy = kCLLocationAccuracyHundredMeters
            manager.requestLocation()
            continuation.invokeOnCancellation {
                manager.stopUpdatingLocation()
                release()
            }
        }

    private fun release() {
        activeManager?.delegate = null
        activeManager = null
        activeDelegate = null
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CLLocation.toCoordinates(): Coordinates =
        coordinate.useContents { Coordinates(lat = latitude, lon = longitude) }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 15_000L
        const val MAX_CACHED_AGE_SECONDS = 30 * 60.0
    }
}
