package pl.kacper.misterski.rangestats.feature.session.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import pl.kacper.misterski.rangestats.core.data.database.range.QueriedCellEntity
import pl.kacper.misterski.rangestats.core.data.database.range.RangeEntity
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeRemoteDataSource
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.currentTimeMillis
import pl.kacper.misterski.rangestats.feature.session.data.mapper.coordinates
import pl.kacper.misterski.rangestats.feature.session.data.mapper.toDomain
import pl.kacper.misterski.rangestats.feature.session.data.mapper.toEntity
import pl.kacper.misterski.rangestats.feature.session.domain.converter.GeoCellConverter
import pl.kacper.misterski.rangestats.feature.session.domain.converter.GeoDistanceConverter
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.model.RangeSource
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository
import kotlin.math.sign
import kotlin.uuid.Uuid

class RangeRepositoryImpl(
    private val rangeDataSource: RangeDataSource,
    private val rangeRemoteDataSource: RangeRemoteDataSource,
    private val geoCellConverter: GeoCellConverter,
    private val geoDistanceConverter: GeoDistanceConverter,
) : RangeRepository {
    override suspend fun getRecentlyUsed(
        limit: Int,
        userCoordinates: Coordinates?,
    ): List<Range> = rangeDataSource.getRecentlyUsed(limit).map { it.toDomain(distanceTo(it, userCoordinates)) }

    override fun getNearby(userCoordinates: Coordinates): Flow<List<Range>> =
        flow {
            val nearby = rangeDataSource.getAll().map { entities -> filterNearby(entities, userCoordinates) }
            val cellId = geoCellConverter.cellIdFor(userCoordinates)
            if (isFresh(cellId)) {
                emitAll(nearby)
                return@flow
            }
            emit(nearby.first())
            refreshCell(cellId, userCoordinates)
            emitAll(nearby)
        }.distinctUntilChanged()

    override suspend fun getAll(userCoordinates: Coordinates?): List<Range> =
        rangeDataSource.getAll().first().map { it.toDomain(distanceTo(it, userCoordinates)) }

    override suspend fun addManualRange(
        name: String,
        coordinates: Coordinates?,
    ): Range {
        val entity =
            RangeEntity(
                id = Uuid.random().toString(),
                name = name,
                lat = coordinates?.lat,
                lon = coordinates?.lon,
                source = RangeSource.MANUAL.name,
                lastUsedAt = null,
                createdAt = currentTimeMillis(),
            )
        rangeDataSource.upsert(entity)
        return entity.toDomain(distanceMeters = null)
    }

    override suspend fun markAsUsed(rangeId: String) {
        rangeDataSource.markAsUsed(rangeId, currentTimeMillis())
    }

    private suspend fun isFresh(cellId: String): Boolean {
        val lastQueriedAt = rangeDataSource.getQueriedCell(cellId)?.lastQueriedAt ?: return false
        return currentTimeMillis() - lastQueriedAt in 0 until CELL_TTL_MILLIS
    }

    private suspend fun refreshCell(
        cellId: String,
        userCoordinates: Coordinates,
    ) {
        val cellCenter = geoCellConverter.cellCenterFor(userCoordinates)
        val remoteRanges = rangeRemoteDataSource.fetchRanges(cellCenter, queryRadiusMeters(cellCenter))
        val now = currentTimeMillis()
        rangeDataSource.upsertAllRemote(remoteRanges.map { it.toEntity(createdAt = now) })
        rangeDataSource.upsertQueriedCell(QueriedCellEntity(cellId = cellId, lastQueriedAt = now))
    }

    private fun queryRadiusMeters(cellCenter: Coordinates): Int {
        val halfCell = GeoCellConverter.CELL_SIZE_DEGREES / 2
        val cornerNearestEquator =
            Coordinates(
                lat = cellCenter.lat - halfCell * cellCenter.lat.sign,
                lon = cellCenter.lon + halfCell,
            )
        val halfDiagonal = geoDistanceConverter.metersBetween(cellCenter, cornerNearestEquator)
        return (halfDiagonal + NEARBY_RADIUS_METERS).toInt()
    }

    private fun filterNearby(
        entities: List<RangeEntity>,
        userCoordinates: Coordinates,
    ): List<Range> =
        entities
            .mapNotNull { entity ->
                val distance = distanceTo(entity, userCoordinates) ?: return@mapNotNull null
                if (distance <= NEARBY_RADIUS_METERS) entity.toDomain(distance) else null
            }.sortedBy { it.distanceMeters }

    private fun distanceTo(
        entity: RangeEntity,
        userCoordinates: Coordinates?,
    ): Double? {
        val rangeCoordinates = entity.coordinates() ?: return null
        return userCoordinates?.let { geoDistanceConverter.metersBetween(it, rangeCoordinates) }
    }

    private companion object {
        const val CELL_TTL_MILLIS = 30L * 24 * 60 * 60 * 1000
        const val NEARBY_RADIUS_METERS = 50_000.0
    }
}
