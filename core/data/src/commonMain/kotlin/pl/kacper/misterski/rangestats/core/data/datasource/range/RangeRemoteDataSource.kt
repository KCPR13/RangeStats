package pl.kacper.misterski.rangestats.core.data.datasource.range

import pl.kacper.misterski.rangestats.core.data.remote.OverpassRange
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

interface RangeRemoteDataSource {
    suspend fun fetchRanges(
        center: Coordinates,
        radiusMeters: Int,
    ): List<OverpassRange>
}
