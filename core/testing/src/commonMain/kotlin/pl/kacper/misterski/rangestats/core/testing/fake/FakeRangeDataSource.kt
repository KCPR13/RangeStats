package pl.kacper.misterski.rangestats.core.testing.fake

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pl.kacper.misterski.rangestats.core.data.database.range.QueriedCellEntity
import pl.kacper.misterski.rangestats.core.data.database.range.RangeEntity
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeDataSource

class FakeRangeDataSource : RangeDataSource {
    private val rangesFlow = MutableStateFlow<List<RangeEntity>>(emptyList())
    val queriedCells: MutableList<QueriedCellEntity> = mutableListOf()

    override fun getAll() = rangesFlow.asStateFlow()

    override suspend fun getRecentlyUsed(limit: Int): List<RangeEntity> =
        rangesFlow.value
            .filter { it.lastUsedAt != null }
            .sortedByDescending { it.lastUsedAt }
            .take(limit)

    override suspend fun upsert(entity: RangeEntity) {
        rangesFlow.update { current -> current.filterNot { it.id == entity.id } + entity }
    }

    override suspend fun upsertAllRemote(entities: List<RangeEntity>) {
        entities.forEach { entity ->
            val existing = rangesFlow.value.firstOrNull { it.id == entity.id }
            upsert(
                if (existing == null) {
                    entity.copy(lastUsedAt = null)
                } else {
                    existing.copy(name = entity.name, lat = entity.lat, lon = entity.lon)
                },
            )
        }
    }

    override suspend fun markAsUsed(
        id: String,
        timestamp: Long,
    ) {
        rangesFlow.update { current ->
            current.map { if (it.id == id) it.copy(lastUsedAt = timestamp) else it }
        }
    }

    override suspend fun getQueriedCell(cellId: String): QueriedCellEntity? =
        queriedCells.firstOrNull { it.cellId == cellId }

    override suspend fun upsertQueriedCell(entity: QueriedCellEntity) {
        queriedCells.removeAll { it.cellId == entity.cellId }
        queriedCells.add(entity)
    }
}
