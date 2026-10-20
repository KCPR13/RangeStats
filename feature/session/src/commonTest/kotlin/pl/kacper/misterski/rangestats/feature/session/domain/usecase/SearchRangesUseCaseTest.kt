package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.feature.session.domain.converter.PolishTextNormalizer
import kotlin.test.assertEquals
import kotlin.test.assertTrue

val SearchRangesUseCaseTest by testSuite {

    test("query without diacritics matches name with diacritics") {
        // Given
        val repository = FakeRangeRepository()
        repository.ranges =
            listOf(
                testRange(id = "1", name = "Strzelnica Leśna"),
                testRange(id = "2", name = "Tor Północ"),
            )
        val useCase = SearchRangesUseCase(repository, PolishTextNormalizer(), testDispatcher)

        // When
        val result = useCase(query = "lesna", userCoordinates = null).first()

        // Then
        assertEquals(listOf("1"), result.map { it.id })
    }

    test("query is case insensitive including Polish letters") {
        // Given
        val repository = FakeRangeRepository()
        repository.ranges = listOf(testRange(id = "1", name = "Strzelnica Łódź"))
        val useCase = SearchRangesUseCase(repository, PolishTextNormalizer(), testDispatcher)

        // When
        val result = useCase(query = "LODZ", userCoordinates = null).first()

        // Then
        assertEquals(listOf("1"), result.map { it.id })
    }

    test("results are sorted by distance with unknown distance last") {
        // Given
        val repository = FakeRangeRepository()
        repository.ranges =
            listOf(
                testRange(id = "unknown", name = "Strzelnica A", distanceMeters = null),
                testRange(id = "far", name = "Strzelnica B", distanceMeters = 30_000.0),
                testRange(id = "near", name = "Strzelnica C", distanceMeters = 2_000.0),
            )
        val useCase = SearchRangesUseCase(repository, PolishTextNormalizer(), testDispatcher)

        // When
        val result = useCase(query = "strzelnica", userCoordinates = null).first()

        // Then
        assertEquals(listOf("near", "far", "unknown"), result.map { it.id })
    }

    test("query without match returns empty list") {
        // Given
        val repository = FakeRangeRepository()
        repository.ranges = listOf(testRange(id = "1", name = "Strzelnica Leśna"))
        val useCase = SearchRangesUseCase(repository, PolishTextNormalizer(), testDispatcher)

        // When
        val result = useCase(query = "kraków", userCoordinates = null).first()

        // Then
        assertTrue(result.isEmpty())
    }
}
