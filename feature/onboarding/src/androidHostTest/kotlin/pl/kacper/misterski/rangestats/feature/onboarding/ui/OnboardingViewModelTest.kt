package pl.kacper.misterski.rangestats.feature.onboarding.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pl.kacper.misterski.rangestats.core.domain.converter.UnitConverter
import pl.kacper.misterski.rangestats.core.domain.enums.AppPermission
import pl.kacper.misterski.rangestats.core.domain.enums.PermissionStatus
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.models.Weapon
import pl.kacper.misterski.rangestats.core.domain.repository.PermissionRepository
import pl.kacper.misterski.rangestats.core.domain.repository.WeaponRepository
import pl.kacper.misterski.rangestats.core.domain.usecase.CheckPermissionStatusUseCase
import pl.kacper.misterski.rangestats.core.domain.usecase.GetWeaponsUseCase
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.ui.Res
import pl.kacper.misterski.rangestats.core.ui.core_unit_suffix_meters
import pl.kacper.misterski.rangestats.core.ui.core_unit_suffix_yards
import pl.kacper.misterski.rangestats.core.navigation.BottomNavDestination
import pl.kacper.misterski.rangestats.core.navigation.NavOptions
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.core.navigation.NavigatorCommand
import pl.kacper.misterski.rangestats.feature.onboarding.domain.usecase.CompleteOnboardingUseCase
import pl.kacper.misterski.rangestats.feature.onboarding.domain.usecase.FakeOnboardingRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() =
        OnboardingViewModel(
            completeOnboardingUseCase = CompleteOnboardingUseCase(FakeOnboardingRepository()),
            checkPermissionStatusUseCase = CheckPermissionStatusUseCase(StubPermissionRepository()),
            getWeaponsUseCase = GetWeaponsUseCase(StubWeaponRepository(), Dispatchers.Unconfined),
            unitConverter = UnitConverter(),
            navigator = StubNavigator(),
            logger = StubLogger(),
        )

    @Test
    fun `should step distance by 5 meters and show meters label in metric`() =
        runTest {
            // Given
            val vm = viewModel()

            // When
            vm.onAction(OnboardingAction.IncrementDistance)

            // Then
            assertEquals(30, vm.uiModel.value.defaultDistanceMeters)
            assertEquals(30, vm.uiModel.value.distanceDisplay.value)
            assertEquals(Res.string.core_unit_suffix_meters, vm.uiModel.value.distanceDisplay.unitSuffix)
        }

    @Test
    fun `should show default distance in yards when imperial is selected`() =
        runTest {
            // Given
            val vm = viewModel()

            // When
            vm.onAction(OnboardingAction.SelectUnitSystem(UnitSystem.IMPERIAL))

            // Then 25 m -> round(25 / 0.9144) = 27 yd
            assertEquals(27, vm.uiModel.value.distanceDisplay.value)
            assertEquals(Res.string.core_unit_suffix_yards, vm.uiModel.value.distanceDisplay.unitSuffix)
        }

    @Test
    fun `should step distance by 5 yards and store meters when imperial is selected`() =
        runTest {
            // Given
            val vm = viewModel()
            vm.onAction(OnboardingAction.SelectUnitSystem(UnitSystem.IMPERIAL))

            // When 27 yd + 5 yd = 32 yd -> round(32 * 0.9144) = 29 m
            vm.onAction(OnboardingAction.IncrementDistance)

            // Then
            assertEquals(29, vm.uiModel.value.defaultDistanceMeters)
            assertEquals(32, vm.uiModel.value.distanceDisplay.value)
            assertEquals(Res.string.core_unit_suffix_yards, vm.uiModel.value.distanceDisplay.unitSuffix)
        }

    private class StubPermissionRepository : PermissionRepository {
        override suspend fun getStatus(permission: AppPermission): PermissionStatus = PermissionStatus.DENIED
    }

    private class StubWeaponRepository : WeaponRepository {
        override suspend fun getAllWeapons(): List<Weapon> = emptyList()

        override suspend fun getWeaponByName(name: String): Weapon? = null

        override suspend fun addWeapon(weapon: Weapon) = Unit

        override suspend fun deleteWeapon(name: String) = Unit
    }

    private class StubNavigator : Navigator {
        override val commands: Flow<NavigatorCommand> = emptyFlow()

        override fun navigateTo(
            route: AppRoutes,
            options: NavOptions,
        ) = Unit

        override fun navigateToBottomNav(destination: BottomNavDestination) = Unit

        override fun back() = Unit
    }

    private class StubLogger : Logger {
        override fun d(
            tag: String,
            message: String,
            throwable: Throwable?,
        ) = Unit

        override fun i(
            tag: String,
            message: String,
            throwable: Throwable?,
        ) = Unit

        override fun w(
            tag: String,
            message: String,
            throwable: Throwable?,
        ) = Unit

        override fun e(
            tag: String,
            message: String,
            throwable: Throwable?,
        ) = Unit
    }
}
