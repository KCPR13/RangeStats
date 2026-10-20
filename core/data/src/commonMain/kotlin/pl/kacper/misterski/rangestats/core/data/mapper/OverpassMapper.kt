package pl.kacper.misterski.rangestats.core.data.mapper

import pl.kacper.misterski.rangestats.core.data.remote.OverpassElementResponse
import pl.kacper.misterski.rangestats.core.data.remote.OverpassRange
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

private const val NAME_TAG = "name"

fun OverpassElementResponse.toOverpassRange(): OverpassRange? {
    val name = tags[NAME_TAG]?.takeIf { it.isNotBlank() }
    val coordinates = coordinates()
    return if (name != null && coordinates != null) {
        OverpassRange(id = "$type/$id", name = name, coordinates = coordinates)
    } else {
        null
    }
}

private fun OverpassElementResponse.coordinates(): Coordinates? =
    when {
        lat != null && lon != null -> Coordinates(lat = lat, lon = lon)
        center != null -> Coordinates(lat = center.lat, lon = center.lon)
        else -> null
    }
