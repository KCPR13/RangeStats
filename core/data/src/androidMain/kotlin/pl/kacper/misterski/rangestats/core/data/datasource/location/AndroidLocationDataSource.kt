package pl.kacper.misterski.rangestats.core.data.datasource.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.coroutines.resume

internal class AndroidLocationDataSource(
    private val context: Context,
    private val locationManager: LocationManager,
) : LocationDataSource {
    override suspend fun getCurrentLocation(): Coordinates? {
        val provider = resolveProvider() ?: return null

        return try {
            freshLastKnownLocation(provider)?.toCoordinates()
                ?: withTimeoutOrNull(LOCATION_TIMEOUT_MS) { requestSingleLocation(provider) }
        } catch (_: SecurityException) {
            null
        }
    }

    private fun resolveProvider(): String? {
        val hasFine = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        val hasCoarse = isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
        return when {
            hasFine && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            (hasFine || hasCoarse) && locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            else -> null
        }
    }

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private fun freshLastKnownLocation(provider: String): Location? {
        val location = locationManager.getLastKnownLocation(provider) ?: return null
        val ageMs = (SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / NANOS_IN_MILLI
        return location.takeIf { ageMs <= MAX_LAST_KNOWN_AGE_MS }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(provider: String): Coordinates =
        suspendCancellableCoroutine { continuation ->
            val listener =
                object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        if (continuation.isActive) continuation.resume(location.toCoordinates())
                    }
                }

            locationManager.requestLocationUpdates(
                provider,
                MIN_UPDATE_INTERVAL_MS,
                MIN_UPDATE_DISTANCE_M,
                listener,
                Looper.getMainLooper(),
            )
            continuation.invokeOnCancellation { locationManager.removeUpdates(listener) }
        }

    private fun Location.toCoordinates() = Coordinates(lat = latitude, lon = longitude)

    private companion object {
        const val MIN_UPDATE_INTERVAL_MS = 0L
        const val MIN_UPDATE_DISTANCE_M = 0f
        const val LOCATION_TIMEOUT_MS = 15_000L
        const val MAX_LAST_KNOWN_AGE_MS = 30 * 60 * 1000L
        const val NANOS_IN_MILLI = 1_000_000L
    }
}
