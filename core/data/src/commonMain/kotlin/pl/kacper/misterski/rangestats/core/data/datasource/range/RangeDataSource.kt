package pl.kacper.misterski.rangestats.core.data.datasource.range

import kotlinx.coroutines.flow.Flow
import pl.kacper.misterski.rangestats.core.data.database.range.QueriedCellEntity
import pl.kacper.misterski.rangestats.core.data.database.range.RangeEntity

interface RangeDataSource {
    fun getAll(): Flow<List<RangeEntity>>

    suspend fun getRecentlyUsed(limit: Int): List<RangeEntity>

    suspend fun upsert(entity: RangeEntity)

    suspend fun upsertAllRemote(entities: List<RangeEntity>)

    suspend fun markAsUsed(
        id: String,
        timestamp: Long,
    )

    suspend fun getQueriedCell(cellId: String): QueriedCellEntity?

    suspend fun upsertQueriedCell(entity: QueriedCellEntity)
}
