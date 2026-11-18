package pl.kacper.misterski.rangestats.feature.session.ui.dashboard

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.models.UserProfile
import pl.kacper.misterski.rangestats.core.domain.usecase.GetUserProfileUseCase
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.testing.fake.FakeLogger
import pl.kacper.misterski.rangestats.core.testing.fake.FakeNavigator
import pl.kacper.misterski.rangestats.core.testing.fake.FakeProfileRepository
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import kotlin.test.assertEquals

private class Fixture(
    displayName: String = "Test User",
    error: Exception? = null,
) {
    val navigator = FakeNavigator()
    val logger = FakeLogger()
    val repository =
        FakeProfileRepository().apply {
            profile = UserProfile(displayName = displayName, units = UnitSystem.METRIC, defaultDistanceMeters = 25)
            getUserProfileError = error
        }

    val viewModel =
        DashboardViewModel(
            getUserProfileUseCase = GetUserProfileUseCase(repository, testDispatcher),
            navigator = navigator,
            logger = logger,
        )
}

@OptIn(ExperimentalCoroutinesApi::class)
private suspend fun withMainDispatcher(block: suspend () -> Unit) {
    Dispatchers.setMain(testDispatcher)
    try {
        block()
    } finally {
        Dispatchers.resetMain()
    }
}

val DashboardViewModelTest by testSuite {

    test("OnStart exposes the saved display name") {
        withMainDispatcher {
            // Given
            val fixture = Fixture(displayName = "Kacper")

            // When
            fixture.viewModel.onAction(DashboardAction.OnStart)

            // Then
            assertEquals("Kacper", fixture.viewModel.uiModel.value.displayName)
        }
    }

    test("OnStart with empty display name keeps it empty") {
        withMainDispatcher {
            // Given
            val fixture = Fixture(displayName = "")

            // When
            fixture.viewModel.onAction(DashboardAction.OnStart)

            // Then
            assertEquals("", fixture.viewModel.uiModel.value.displayName)
        }
    }

    test("OnStart trims surrounding whitespace from the display name") {
        withMainDispatcher {
            // Given
            val fixture = Fixture(displayName = "  Kacper  ")

            // When
            fixture.viewModel.onAction(DashboardAction.OnStart)

            // Then
            assertEquals("Kacper", fixture.viewModel.uiModel.value.displayName)
        }
    }

    test("OnStart with whitespace-only display name results in empty name") {
        withMainDispatcher {
            // Given
            val fixture = Fixture(displayName = "   ")

            // When
            fixture.viewModel.onAction(DashboardAction.OnStart)

            // Then
            assertEquals("", fixture.viewModel.uiModel.value.displayName)
        }
    }

    test("OnStart keeps empty name and logs one error when profile read fails") {
        withMainDispatcher {
            // Given
            val fixture = Fixture(displayName = "Kacper", error = IllegalStateException("datastore failure"))

            // When
            fixture.viewModel.onAction(DashboardAction.OnStart)

            // Then
            assertEquals("", fixture.viewModel.uiModel.value.displayName)
            assertEquals(1, fixture.logger.errors.size)
        }
    }

    test("OpenHistory navigates to history") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()

            // When
            fixture.viewModel.onAction(DashboardAction.OpenHistory)

            // Then
            assertEquals(AppRoutes.History, fixture.navigator.navigatedTo.single().first)
        }
    }
}
