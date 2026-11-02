package pl.kacper.misterski.rangestats.feature.ballistics.ui.calculator

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pl.kacper.misterski.rangestats.core.domain.enums.Caliber
import pl.kacper.misterski.rangestats.core.testing.fake.FakeLogger
import pl.kacper.misterski.rangestats.core.testing.fake.FakeNavigator
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.core.ui.component.toggle.TacSegmentedToggleOptionUiModel
import pl.kacper.misterski.rangestats.feature.ballistics.domain.model.BcModel
import pl.kacper.misterski.rangestats.feature.ballistics.domain.model.CaliberPreset
import pl.kacper.misterski.rangestats.feature.ballistics.domain.usecase.CalculateTrajectoryUseCase
import pl.kacper.misterski.rangestats.feature.ballistics.domain.usecase.FakeBallisticsRepository
import pl.kacper.misterski.rangestats.feature.ballistics.domain.usecase.GetCaliberPresetsUseCase
import pl.kacper.misterski.rangestats.feature.ballistics.domain.validator.BallisticsInputValidator
import rangestats.feature.ballistics.generated.resources.Res
import rangestats.feature.ballistics.generated.resources.ballistics_bc_model_g1
import rangestats.feature.ballistics.generated.resources.ballistics_bc_model_g7
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BallisticsViewModelTest {
    private val presets =
        listOf(
            CaliberPreset(Caliber.WIN_308, ".308 Win", 800.0, 175.0, 0.475),
            CaliberPreset(Caliber.CREEDMOOR_6_5, "6.5 Creedmoor", 820.0, 140.0, 0.610),
        )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(presets: List<CaliberPreset> = this.presets): BallisticsViewModel =
        BallisticsViewModel(
            getCaliberPresetsUseCase = GetCaliberPresetsUseCase(FakeBallisticsRepository(presets), testDispatcher),
            calculateTrajectoryUseCase = CalculateTrajectoryUseCase(testDispatcher),
            ballisticsInputValidator = BallisticsInputValidator(),
            navigator = FakeNavigator(),
            logger = FakeLogger(),
        )

    private fun bcOptions(g1Selected: Boolean) =
        listOf(
            TacSegmentedToggleOptionUiModel(Res.string.ballistics_bc_model_g1, g1Selected),
            TacSegmentedToggleOptionUiModel(Res.string.ballistics_bc_model_g7, !g1Selected),
        )

    @Test
    fun `should expose bc model options with G1 selected after on start`() =
        runTest {
            // Given
            val vm = viewModel()

            // When
            vm.onAction(BallisticsAction.OnStart)

            // Then
            assertEquals(bcOptions(g1Selected = true), vm.uiModel.value.bcModelOptions)
        }

    @Test
    fun `should expose bc model options with G1 selected when preset list is empty`() =
        runTest {
            // Given
            val vm = viewModel(presets = emptyList())

            // When
            vm.onAction(BallisticsAction.OnStart)

            // Then
            assertEquals(bcOptions(g1Selected = true), vm.uiModel.value.bcModelOptions)
        }

    @Test
    fun `should move bc model option selection to G7 when G7 is selected`() =
        runTest {
            // Given
            val vm = viewModel()
            vm.onAction(BallisticsAction.OnStart)

            // When
            vm.onAction(BallisticsAction.SelectBcModel(BcModel.G7.ordinal))

            // Then
            assertEquals(BcModel.G7, vm.uiModel.value.bcModel)
            assertEquals(bcOptions(g1Selected = false), vm.uiModel.value.bcModelOptions)
        }

    @Test
    fun `should ignore bc model selection when index is out of range`() =
        runTest {
            // Given
            val vm = viewModel()
            vm.onAction(BallisticsAction.OnStart)

            // When
            vm.onAction(BallisticsAction.SelectBcModel(BcModel.entries.size))

            // Then
            assertEquals(BcModel.G1, vm.uiModel.value.bcModel)
            assertEquals(bcOptions(g1Selected = true), vm.uiModel.value.bcModelOptions)
        }

    @Test
    fun `should reset bc model options to G1 when preset is selected`() =
        runTest {
            // Given
            val vm = viewModel()
            vm.onAction(BallisticsAction.OnStart)
            vm.onAction(BallisticsAction.SelectBcModel(BcModel.G7.ordinal))

            // When
            vm.onAction(BallisticsAction.SelectPreset("6.5 Creedmoor"))

            // Then
            assertEquals(BcModel.G1, vm.uiModel.value.bcModel)
            assertEquals(bcOptions(g1Selected = true), vm.uiModel.value.bcModelOptions)
            assertEquals("820", vm.uiModel.value.muzzleVelocity)
            assertEquals("140", vm.uiModel.value.bulletMass)
        }

    @Test
    fun `should keep bc model options unchanged when preset name is unknown`() =
        runTest {
            // Given
            val vm = viewModel()
            vm.onAction(BallisticsAction.OnStart)
            vm.onAction(BallisticsAction.SelectBcModel(BcModel.G7.ordinal))

            // When
            vm.onAction(BallisticsAction.SelectPreset("unknown"))

            // Then
            assertEquals(BcModel.G7, vm.uiModel.value.bcModel)
            assertEquals(bcOptions(g1Selected = false), vm.uiModel.value.bcModelOptions)
        }

    @Test
    fun `should show decimal comma in bc field when preset is selected under pl-PL locale`() =
        runTest {
            // Given
            val originalLocale = Locale.getDefault()
            Locale.setDefault(Locale.forLanguageTag("pl-PL"))
            try {
                val vm = viewModel()
                vm.onAction(BallisticsAction.OnStart)

                // When
                vm.onAction(BallisticsAction.SelectPreset("6.5 Creedmoor"))

                // Then
                assertEquals("0,610", vm.uiModel.value.ballisticCoefficient)
            } finally {
                Locale.setDefault(originalLocale)
            }
        }

    @Test
    fun `should calculate without validation error when preset is selected under pl-PL locale`() =
        runTest {
            // Given
            val originalLocale = Locale.getDefault()
            Locale.setDefault(Locale.forLanguageTag("pl-PL"))
            try {
                val vm = viewModel()
                vm.onAction(BallisticsAction.OnStart)
                vm.onAction(BallisticsAction.SelectPreset("6.5 Creedmoor"))
                vm.onAction(BallisticsAction.UpdateZeroRange("100"))
                vm.onAction(BallisticsAction.UpdateTargetDistance("300"))
                vm.onAction(BallisticsAction.UpdateScopeHeight("38"))

                // When
                vm.onAction(BallisticsAction.Calculate)

                // Then
                val state = vm.uiModel.value
                val context = "bc='${state.ballisticCoefficient}' showEmptyFieldsError=${state.showEmptyFieldsError}"
                assertNotNull(state.result, "result is null; $context")
                assertFalse(state.showEmptyFieldsError, "validation error shown; $context")
                assertNull(state.calculationErrorRes, "calculation error; $context")
                assertTrue(state.isCalculateEnabled, "calculate disabled; $context")
            } finally {
                Locale.setDefault(originalLocale)
            }
        }
}
