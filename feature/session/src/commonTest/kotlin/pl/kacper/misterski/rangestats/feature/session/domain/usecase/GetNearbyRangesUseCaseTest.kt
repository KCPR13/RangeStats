package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import kotlin.test.assertEquals

val GetNearbyRangesUseCaseTest by testSuite {

    test("emits nearby ranges from repository") {
        // Given
        val repository = FakeRangeRepository()
        repository.ranges = listOf(testRange(id = "near", distanceMeters = 1_500.0), testRange(id = "no-location"))
        val useCase = GetNearbyRangesUseCase(repository, testDispatcher)

        // When
        val result = useCase(userCoordinates = Coordinates(lat = 52.23, lon = 21.01)).first()

        // Then
        assertEquals(listOf("near"), result.map { it.id })
    }
}
