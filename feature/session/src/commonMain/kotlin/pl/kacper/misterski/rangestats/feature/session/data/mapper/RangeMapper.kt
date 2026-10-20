package pl.kacper.misterski.rangestats.feature.session.data.mapper

import pl.kacper.misterski.rangestats.core.data.database.range.RangeEntity
import pl.kacper.misterski.rangestats.core.data.remote.OverpassRange
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.model.RangeSource

fun RangeEntity.toDomain(distanceMeters: Double?): Range =
    Range(
        id = id,
        name = name,
        coordinates = coordinates(),
        source = RangeSource.valueOf(source),
        distanceMeters = distanceMeters,
        lastUsedAt = lastUsedAt,
    )

fun RangeEntity.coordinates(): Coordinates? =
    lat?.let { lat ->
        lon?.let { lon -> Coordinates(lat = lat, lon = lon) }
    }

fun OverpassRange.toEntity(createdAt: Long): RangeEntity =
    RangeEntity(
        id = id,
        name = name,
        lat = coordinates.lat,
        lon = coordinates.lon,
        source = RangeSource.OSM.name,
        lastUsedAt = null,
        createdAt = createdAt,
    )
