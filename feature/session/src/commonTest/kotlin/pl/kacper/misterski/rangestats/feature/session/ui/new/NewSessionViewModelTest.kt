package pl.kacper.misterski.rangestats.feature.session.ui.new

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import pl.kacper.misterski.rangestats.core.domain.usecase.GetWeaponsUseCase
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.navigation.NavOptions
import pl.kacper.misterski.rangestats.core.testing.fake.FakeLogger
import pl.kacper.misterski.rangestats.core.testing.fake.FakeNavigator
import pl.kacper.misterski.rangestats.core.testing.fake.FakeSessionDataSource
import pl.kacper.misterski.rangestats.core.testing.fake.FakeVisionDataSource
import pl.kacper.misterski.rangestats.core.testing.fake.FakeWeaponRepository
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.feature.session.data.repository.SessionRepositoryImpl
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.StartSessionUseCase
import pl.kacper.misterski.rangestats.feature.session.ui.RangeSelectedNotifier
import kotlin.test.assertEquals

private class Fixture {
    val navigator = FakeNavigator()

    val viewModel =
        NewSessionViewModel(
            getWeaponsUseCase = GetWeaponsUseCase(FakeWeaponRepository(), testDispatcher),
            startSessionUseCase =
                StartSessionUseCase(SessionRepositoryImpl(FakeSessionDataSource(), FakeVisionDataSource())),
            rangeSelectedNotifier = RangeSelectedNotifier(),
            navigator = navigator,
            logger = FakeLogger(),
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

val NewSessionViewModelTest by testSuite {

    test("OpenSettings navigates to settings") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()

            // When
            fixture.viewModel.onAction(NewSessionAction.OpenSettings)

            // Then
            assertEquals(AppRoutes.Settings, fixture.navigator.navigatedTo.single().first)
            assertEquals(NavOptions(launchSingleTop = true), fixture.navigator.navigatedTo.single().second)
        }
    }
}
