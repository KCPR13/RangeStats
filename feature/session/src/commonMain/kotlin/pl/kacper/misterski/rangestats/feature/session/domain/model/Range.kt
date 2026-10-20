package pl.kacper.misterski.rangestats.feature.session.domain.model

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

data class Range(
    val id: String,
    val name: String,
    val coordinates: Coordinates?,
    val source: RangeSource,
    val distanceMeters: Double?,
    val lastUsedAt: Long?,
)
