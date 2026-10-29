package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pl.kacper.misterski.rangestats.core.testing.fake.FakeLogger
import pl.kacper.misterski.rangestats.core.testing.fake.FakeNavigator
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.FakeLicensesRepository
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.GetLicensesUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LicensesViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(
        repository: FakeLicensesRepository = FakeLicensesRepository(),
        navigator: FakeNavigator = FakeNavigator(),
    ) = LicensesViewModel(
        getLicensesUseCase = GetLicensesUseCase(repository, testDispatcher),
        navigator = navigator,
        logger = FakeLogger(),
    )

    @Test
    fun `on start loads libraries`() =
        runTest {
            val vm = viewModel()
            vm.onAction(LicensesAction.OnStart)

            assertEquals(1, vm.uiModel.value.libraries.size)
            assertEquals(
                "Kotlin Coroutines",
                vm.uiModel.value.libraries
                    .first()
                    .name,
            )
        }

    @Test
    fun `toggle expand flips the targeted row only`() =
        runTest {
            val repository =
                FakeLicensesRepository().apply {
                    licenses = licenses + licenses.first().copy(name = "Koin")
                }
            val vm = viewModel(repository = repository)
            vm.onAction(LicensesAction.OnStart)

            vm.onAction(LicensesAction.ToggleExpand(1))

            assertTrue(
                vm.uiModel.value.libraries[1]
                    .isExpanded,
            )
            assertEquals(
                false,
                vm.uiModel.value.libraries[0]
                    .isExpanded,
            )
        }

    @Test
    fun `back navigates back`() =
        runTest {
            val navigator = FakeNavigator()
            val vm = viewModel(navigator = navigator)

            vm.onAction(LicensesAction.Back)

            assertEquals(1, navigator.backCallCount)
        }
}
