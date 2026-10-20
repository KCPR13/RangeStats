package pl.kacper.misterski.rangestats.core.data.remote

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

data class OverpassRange(
    val id: String,
    val name: String,
    val coordinates: Coordinates,
)
