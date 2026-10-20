package pl.kacper.misterski.rangestats.feature.session.domain.converter

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class GeoDistanceConverter {
    fun metersBetween(
        from: Coordinates,
        to: Coordinates,
    ): Double {
        val deltaLat = (to.lat - from.lat).toRadians()
        val deltaLon = (to.lon - from.lon).toRadians()
        val haversine =
            sin(deltaLat / 2).pow(2) +
                cos(from.lat.toRadians()) * cos(to.lat.toRadians()) * sin(deltaLon / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(sqrt(haversine))
    }

    private fun Double.toRadians(): Double = this * PI / DEGREES_IN_HALF_TURN

    private companion object {
        const val EARTH_RADIUS_METERS = 6_371_000.0
        const val DEGREES_IN_HALF_TURN = 180.0
    }
}
