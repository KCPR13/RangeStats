package pl.kacper.misterski.rangestats.feature.settings.ui.weapon.add

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pl.kacper.misterski.rangestats.core.domain.enums.WeaponType
import pl.kacper.misterski.rangestats.core.domain.usecase.AddWeaponUseCase
import pl.kacper.misterski.rangestats.core.testing.fake.FakeLogger
import pl.kacper.misterski.rangestats.core.testing.fake.FakeNavigator
import pl.kacper.misterski.rangestats.core.testing.fake.FakeWeaponRepository
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.feature.settings.ui.WeaponAddedNotifier
import rangestats.feature.settings.generated.resources.Res
import rangestats.feature.settings.generated.resources.weapon_badge_pistol
import rangestats.feature.settings.generated.resources.weapon_badge_revolver
import rangestats.feature.settings.generated.resources.weapon_badge_rifle
import rangestats.feature.settings.generated.resources.weapon_badge_shotgun
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AddWeaponViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() =
        AddWeaponViewModel(
            addWeaponUseCase = AddWeaponUseCase(FakeWeaponRepository(), testDispatcher),
            navigator = FakeNavigator(),
            weaponAddedNotifier = WeaponAddedNotifier(),
            logger = FakeLogger(),
        )

    @Test
    fun `should fill weapon type options with pistol selected on start`() =
        runTest {
            // Given
            val vm = viewModel()

            // When
            vm.onAction(AddWeaponAction.OnStart)

            // Then
            val options = vm.uiModel.value.weaponTypeOptions
            assertEquals(
                listOf(
                    Res.string.weapon_badge_pistol,
                    Res.string.weapon_badge_revolver,
                    Res.string.weapon_badge_shotgun,
                    Res.string.weapon_badge_rifle,
                ),
                options.map { it.labelRes },
            )
            assertEquals(listOf(WeaponType.PISTOL), options.filter { it.selected }.map { it.type })
        }

    @Test
    fun `should move selection and keep label resources when type is selected`() =
        runTest {
            // Given
            val vm = viewModel()
            vm.onAction(AddWeaponAction.OnStart)
            val labelsBefore = vm.uiModel.value.weaponTypeOptions.map { it.labelRes }

            // When
            vm.onAction(AddWeaponAction.TypeSelected(WeaponType.RIFLE))

            // Then
            val options = vm.uiModel.value.weaponTypeOptions
            assertEquals(WeaponType.RIFLE, vm.uiModel.value.selectedType)
            assertEquals(listOf(WeaponType.RIFLE), options.filter { it.selected }.map { it.type })
            assertEquals(labelsBefore, options.map { it.labelRes })
        }
}
