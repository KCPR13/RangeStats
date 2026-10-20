package pl.kacper.misterski.rangestats.feature.session.data.repository

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import pl.kacper.misterski.rangestats.core.data.database.range.QueriedCellEntity
import pl.kacper.misterski.rangestats.core.data.database.range.RangeEntity
import pl.kacper.misterski.rangestats.core.data.remote.OverpassRange
import pl.kacper.misterski.rangestats.core.domain.exceptions.OverpassUnavailableException
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.core.testing.fake.FakeRangeDataSource
import pl.kacper.misterski.rangestats.core.testing.fake.FakeRangeRemoteDataSource
import pl.kacper.misterski.rangestats.feature.session.currentTimeMillis
import pl.kacper.misterski.rangestats.feature.session.domain.converter.GeoCellConverter
import pl.kacper.misterski.rangestats.feature.session.domain.converter.GeoDistanceConverter
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.model.RangeSource
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val warsaw = Coordinates(lat = 52.23, lon = 21.01)
private val geoCellConverter = GeoCellConverter()

private fun rangeEntity(
    id: String,
    lat: Double?,
    lon: Double?,
    lastUsedAt: Long? = null,
) = RangeEntity(
    id = id,
    name = "Range $id",
    lat = lat,
    lon = lon,
    source = RangeSource.OSM.name,
    lastUsedAt = lastUsedAt,
    createdAt = 0L,
)

private fun repository(
    rangeDataSource: FakeRangeDataSource,
    rangeRemoteDataSource: FakeRangeRemoteDataSource = FakeRangeRemoteDataSource(),
) = RangeRepositoryImpl(rangeDataSource, rangeRemoteDataSource, geoCellConverter, GeoDistanceConverter())

private suspend fun FakeRangeDataSource.markCellFresh(coordinates: Coordinates) {
    upsertQueriedCell(QueriedCellEntity(geoCellConverter.cellIdFor(coordinates), currentTimeMillis()))
}

val RangeRepositoryImplTest by testSuite {

    test("fresh cell does not query remote") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        val rangeRemoteDataSource = FakeRangeRemoteDataSource()
        rangeDataSource.upsert(rangeEntity(id = "node/1", lat = 52.25, lon = 21.0))
        rangeDataSource.markCellFresh(warsaw)

        // When
        val result = repository(rangeDataSource, rangeRemoteDataSource).getNearby(warsaw).take(1).toList()

        // Then
        assertTrue(rangeRemoteDataSource.requests.isEmpty())
        assertEquals(listOf("node/1"), result.single().map { it.id })
    }

    test("stale cell queries remote from cell center and stores results") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        val rangeRemoteDataSource = FakeRangeRemoteDataSource()
        rangeRemoteDataSource.ranges += OverpassRange("way/2", "Remote", Coordinates(lat = 52.25, lon = 21.0))
        rangeDataSource.upsertQueriedCell(QueriedCellEntity(geoCellConverter.cellIdFor(warsaw), lastQueriedAt = 0L))

        // When
        val result = repository(rangeDataSource, rangeRemoteDataSource).getNearby(warsaw).take(2).toList()

        // Then
        assertEquals(geoCellConverter.cellCenterFor(warsaw), rangeRemoteDataSource.requests.single().first)
        assertTrue(rangeRemoteDataSource.requests.single().second > 50_000)
        assertEquals(listOf(emptyList(), listOf("way/2")), result.map { ranges -> ranges.map { it.id } })
        val queriedCell = assertNotNull(rangeDataSource.getQueriedCell(geoCellConverter.cellIdFor(warsaw)))
        assertTrue(queriedCell.lastQueriedAt > 0L)
    }

    test("remote failure emits cache, then fails and leaves cell unmarked") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        val rangeRemoteDataSource = FakeRangeRemoteDataSource()
        rangeDataSource.upsert(rangeEntity(id = "node/1", lat = 52.25, lon = 21.0))
        rangeRemoteDataSource.failure = OverpassUnavailableException("test")
        val emitted = mutableListOf<List<Range>>()

        // When
        assertFailsWith<OverpassUnavailableException> {
            repository(rangeDataSource, rangeRemoteDataSource).getNearby(warsaw).collect { emitted += it }
        }

        // Then
        assertEquals(listOf(listOf("node/1")), emitted.map { ranges -> ranges.map { it.id } })
        assertNull(rangeDataSource.getQueriedCell(geoCellConverter.cellIdFor(warsaw)))
    }

    test("remote refresh keeps lastUsedAt of an existing range") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        val rangeRemoteDataSource = FakeRangeRemoteDataSource()
        rangeDataSource.upsert(rangeEntity(id = "node/1", lat = 52.25, lon = 21.0, lastUsedAt = 1_000L))
        rangeRemoteDataSource.ranges += OverpassRange("node/1", "Renamed", Coordinates(lat = 52.25, lon = 21.0))

        // When
        val result = repository(rangeDataSource, rangeRemoteDataSource).getNearby(warsaw).take(2).toList()

        // Then
        val refreshed = result.last().single()
        assertEquals("Renamed", refreshed.name)
        assertEquals(1_000L, refreshed.lastUsedAt)
    }

    test("nearby skips ranges beyond radius or without coordinates and sorts by distance") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        rangeDataSource.upsert(rangeEntity(id = "far", lat = 50.06, lon = 19.94))
        rangeDataSource.upsert(rangeEntity(id = "no-location", lat = null, lon = null))
        rangeDataSource.upsert(rangeEntity(id = "mid", lat = 52.40, lon = 21.0))
        rangeDataSource.upsert(rangeEntity(id = "near", lat = 52.25, lon = 21.0))
        rangeDataSource.markCellFresh(warsaw)

        // When
        val result =
            repository(rangeDataSource)
                .getNearby(warsaw)
                .take(1)
                .toList()
                .single()

        // Then
        assertEquals(listOf("near", "mid"), result.map { it.id })
    }

    test("manual range without coordinates is stored with null lat and lon") {
        // Given
        val rangeDataSource = FakeRangeDataSource()

        // When
        val range = repository(rangeDataSource).addManualRange(name = "My range", coordinates = null)

        // Then
        val stored = rangeDataSource.getAll().value.single()
        assertEquals(range.id, stored.id)
        assertEquals(RangeSource.MANUAL.name, stored.source)
        assertNull(stored.lat)
        assertNull(stored.lon)
    }

    test("cell queried in the future is treated as stale") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        val rangeRemoteDataSource = FakeRangeRemoteDataSource()
        rangeDataSource.upsertQueriedCell(
            QueriedCellEntity(geoCellConverter.cellIdFor(warsaw), lastQueriedAt = currentTimeMillis() + 60_000L),
        )
        rangeRemoteDataSource.ranges += OverpassRange("way/2", "Remote", Coordinates(lat = 52.25, lon = 21.0))

        // When
        repository(rangeDataSource, rangeRemoteDataSource).getNearby(warsaw).take(2).toList()

        // Then
        assertEquals(1, rangeRemoteDataSource.requests.size)
    }

    test("markAsUsed sets lastUsedAt") {
        // Given
        val rangeDataSource = FakeRangeDataSource()
        rangeDataSource.upsert(rangeEntity(id = "node/1", lat = 52.25, lon = 21.0))

        // When
        repository(rangeDataSource).markAsUsed("node/1")

        // Then
        assertNotNull(
            rangeDataSource
                .getAll()
                .value
                .single()
                .lastUsedAt,
        )
    }
}
