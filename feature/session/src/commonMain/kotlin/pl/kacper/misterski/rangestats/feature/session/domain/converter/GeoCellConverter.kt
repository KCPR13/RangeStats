package pl.kacper.misterski.rangestats.feature.session.domain.converter

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.math.floor

class GeoCellConverter {
    fun cellIdFor(coordinates: Coordinates): String {
        val lat = cellOrigin(coordinates.lat)
        val lon = cellOrigin(coordinates.lon)
        return "${lat}_$lon"
    }

    fun cellCenterFor(coordinates: Coordinates): Coordinates =
        Coordinates(
            lat = cellOrigin(coordinates.lat) + CELL_SIZE_DEGREES / 2,
            lon = cellOrigin(coordinates.lon) + CELL_SIZE_DEGREES / 2,
        )

    private fun cellOrigin(degrees: Double): Double = floor(degrees / CELL_SIZE_DEGREES) * CELL_SIZE_DEGREES + 0.0

    companion object {
        const val CELL_SIZE_DEGREES = 0.5
    }
}
