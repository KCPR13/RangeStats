package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import kotlin.test.assertEquals
import kotlin.test.assertNull

val GetCurrentLocationUseCaseTest by testSuite {

    test("returns coordinates from repository") {
        // Given
        val coordinates = Coordinates(lat = 51.76, lon = 19.46)
        val repository = FakeLocationRepository().apply { location = coordinates }
        val useCase = GetCurrentLocationUseCase(repository, testDispatcher)

        // When
        val result = useCase().first()

        // Then
        assertEquals(coordinates, result)
    }

    test("returns null when location is unavailable") {
        // Given
        val useCase = GetCurrentLocationUseCase(FakeLocationRepository(), testDispatcher)

        // When
        val result = useCase().first()

        // Then
        assertNull(result)
    }
}
