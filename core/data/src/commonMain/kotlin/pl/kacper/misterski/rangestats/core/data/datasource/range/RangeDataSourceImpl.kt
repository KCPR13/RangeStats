package pl.kacper.misterski.rangestats.core.data.datasource.range

import kotlinx.coroutines.flow.Flow
import pl.kacper.misterski.rangestats.core.data.database.range.QueriedCellDao
import pl.kacper.misterski.rangestats.core.data.database.range.QueriedCellEntity
import pl.kacper.misterski.rangestats.core.data.database.range.RangeDao
import pl.kacper.misterski.rangestats.core.data.database.range.RangeEntity

class RangeDataSourceImpl(
    private val rangeDao: RangeDao,
    private val queriedCellDao: QueriedCellDao,
) : RangeDataSource {
    override fun getAll(): Flow<List<RangeEntity>> = rangeDao.getAll()

    override suspend fun getRecentlyUsed(limit: Int): List<RangeEntity> = rangeDao.getRecentlyUsed(limit)

    override suspend fun upsert(entity: RangeEntity) {
        rangeDao.upsert(entity)
    }

    override suspend fun upsertAllRemote(entities: List<RangeEntity>) {
        rangeDao.upsertAllRemote(entities)
    }

    override suspend fun markAsUsed(
        id: String,
        timestamp: Long,
    ) {
        rangeDao.markAsUsed(id, timestamp)
    }

    override suspend fun getQueriedCell(cellId: String): QueriedCellEntity? = queriedCellDao.getByCellId(cellId)

    override suspend fun upsertQueriedCell(entity: QueriedCellEntity) {
        queriedCellDao.upsert(entity)
    }
}
