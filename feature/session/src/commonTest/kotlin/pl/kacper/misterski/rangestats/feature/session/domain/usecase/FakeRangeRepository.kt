package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.yield
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.model.RangeSource
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository

class FakeRangeRepository : RangeRepository {
    var ranges: List<Range> = emptyList()
    val markedAsUsed: MutableList<String> = mutableListOf()
    var requestedRecentLimit: Int? = null
    var nearbyFailure: Throwable? = null

    override suspend fun getRecentlyUsed(
        limit: Int,
        userCoordinates: Coordinates?,
    ): List<Range> {
        requestedRecentLimit = limit
        return ranges
            .filter { it.lastUsedAt != null }
            .sortedByDescending { it.lastUsedAt }
            .take(limit)
    }

    override fun getNearby(userCoordinates: Coordinates): Flow<List<Range>> =
        flow {
            emit(ranges.filter { it.distanceMeters != null })
            nearbyFailure?.let {
                yield()
                throw it
            }
        }

    override suspend fun getAll(userCoordinates: Coordinates?): List<Range> = ranges

    override suspend fun addManualRange(
        name: String,
        coordinates: Coordinates?,
    ): Range =
        Range(
            id = "manual-${ranges.size}",
            name = name,
            coordinates = coordinates,
            source = RangeSource.MANUAL,
            distanceMeters = null,
            lastUsedAt = null,
        ).also { ranges = ranges + it }

    override suspend fun markAsUsed(rangeId: String) {
        markedAsUsed += rangeId
    }
}

fun testRange(
    id: String,
    name: String = "Range $id",
    distanceMeters: Double? = null,
    lastUsedAt: Long? = null,
) = Range(
    id = id,
    name = name,
    coordinates = null,
    source = RangeSource.OSM,
    distanceMeters = distanceMeters,
    lastUsedAt = lastUsedAt,
)
