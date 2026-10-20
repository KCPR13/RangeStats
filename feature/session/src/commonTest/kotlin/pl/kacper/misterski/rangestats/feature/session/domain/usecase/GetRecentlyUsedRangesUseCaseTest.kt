package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import kotlin.test.assertEquals

val GetRecentlyUsedRangesUseCaseTest by testSuite {

    test("returns at most five most recently used ranges, newest first") {
        // Given
        val repository = FakeRangeRepository()
        repository.ranges = (1..7).map { testRange(id = "$it", lastUsedAt = it.toLong()) } + testRange(id = "never")
        val useCase = GetRecentlyUsedRangesUseCase(repository, testDispatcher)

        // When
        val result = useCase(userCoordinates = null).first()

        // Then
        assertEquals(5, repository.requestedRecentLimit)
        assertEquals(listOf("7", "6", "5", "4", "3"), result.map { it.id })
    }
}
