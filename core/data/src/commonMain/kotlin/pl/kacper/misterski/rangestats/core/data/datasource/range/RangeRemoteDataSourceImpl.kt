package pl.kacper.misterski.rangestats.core.data.datasource.range

import pl.kacper.misterski.rangestats.core.data.remote.OverpassApiService
import pl.kacper.misterski.rangestats.core.data.remote.OverpassRange
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

class RangeRemoteDataSourceImpl(
    private val overpassApiService: OverpassApiService,
) : RangeRemoteDataSource {
    override suspend fun fetchRanges(
        center: Coordinates,
        radiusMeters: Int,
    ): List<OverpassRange> = overpassApiService.fetchRanges(center, radiusMeters)
}
