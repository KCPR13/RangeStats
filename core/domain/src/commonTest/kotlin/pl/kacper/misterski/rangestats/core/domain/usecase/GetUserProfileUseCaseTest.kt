package pl.kacper.misterski.rangestats.core.domain.usecase

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.first
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.models.UserProfile
import pl.kacper.misterski.rangestats.core.testing.fake.FakeProfileRepository
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

val GetUserProfileUseCaseTest by testSuite {

    test("emits the profile stored in the repository") {
        // Given
        val expected = UserProfile(displayName = "Kacper", units = UnitSystem.METRIC, defaultDistanceMeters = 50)
        val repository = FakeProfileRepository().apply { profile = expected }
        val useCase = GetUserProfileUseCase(repository, testDispatcher)

        // When
        val result = useCase().first()

        // Then
        assertEquals(expected, result)
    }

    test("propagates the repository exception") {
        // Given
        val repository = FakeProfileRepository().apply { getUserProfileError = IllegalStateException("boom") }
        val useCase = GetUserProfileUseCase(repository, testDispatcher)

        // When / Then
        assertFailsWith<IllegalStateException> { useCase().first() }
    }
}
