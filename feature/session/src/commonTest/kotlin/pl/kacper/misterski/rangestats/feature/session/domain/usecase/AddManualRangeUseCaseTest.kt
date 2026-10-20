package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.feature.session.domain.exceptions.BlankRangeNameException
import pl.kacper.misterski.rangestats.feature.session.domain.model.RangeSource
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

val AddManualRangeUseCaseTest by testSuite {

    test("manual range without location is saved with null coordinates") {
        // Given
        val repository = FakeRangeRepository()
        val useCase = AddManualRangeUseCase(repository, testDispatcher)

        // When
        val range = useCase(name = "Strzelnica pod lasem", coordinates = null).first()

        // Then
        assertNull(range.coordinates)
        assertEquals(RangeSource.MANUAL, range.source)
        assertEquals(listOf(range), repository.ranges)
    }

    test("manual range keeps provided coordinates and trimmed name") {
        // Given
        val repository = FakeRangeRepository()
        val useCase = AddManualRangeUseCase(repository, testDispatcher)
        val coordinates = Coordinates(lat = 52.23, lon = 21.01)

        // When
        val range = useCase(name = "  Tor Wschód  ", coordinates = coordinates).first()

        // Then
        assertEquals("Tor Wschód", range.name)
        assertEquals(coordinates, range.coordinates)
    }

    test("blank name fails with BlankRangeNameException") {
        // Given
        val repository = FakeRangeRepository()
        val useCase = AddManualRangeUseCase(repository, testDispatcher)

        // When
        assertFailsWith<BlankRangeNameException> {
            useCase(name = "   ", coordinates = null).first()
        }

        // Then
        assertTrue(repository.ranges.isEmpty())
    }
}
