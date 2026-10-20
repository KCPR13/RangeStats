package pl.kacper.misterski.rangestats.core.testing.fake

import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeRemoteDataSource
import pl.kacper.misterski.rangestats.core.data.remote.OverpassRange
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

class FakeRangeRemoteDataSource : RangeRemoteDataSource {
    val ranges: MutableList<OverpassRange> = mutableListOf()
    val requests: MutableList<Pair<Coordinates, Int>> = mutableListOf()
    var failure: Throwable? = null

    override suspend fun fetchRanges(
        center: Coordinates,
        radiusMeters: Int,
    ): List<OverpassRange> {
        requests += center to radiusMeters
        failure?.let { throw it }
        return ranges.toList()
    }
}
