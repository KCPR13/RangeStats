package pl.kacper.misterski.rangestats.feature.session.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range

interface RangeRepository {
    suspend fun getRecentlyUsed(
        limit: Int,
        userCoordinates: Coordinates?,
    ): List<Range>

    fun getNearby(userCoordinates: Coordinates): Flow<List<Range>>

    suspend fun getAll(userCoordinates: Coordinates?): List<Range>

    suspend fun addManualRange(
        name: String,
        coordinates: Coordinates?,
    ): Range

    suspend fun markAsUsed(rangeId: String)
}
