package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import kotlin.test.assertEquals

val SelectRangeUseCaseTest by testSuite {

    test("selecting a range marks it as used") {
        // Given
        val repository = FakeRangeRepository()
        val useCase = SelectRangeUseCase(repository, testDispatcher)

        // When
        useCase(rangeId = "node/123").first()

        // Then
        assertEquals(listOf("node/123"), repository.markedAsUsed)
    }
}
