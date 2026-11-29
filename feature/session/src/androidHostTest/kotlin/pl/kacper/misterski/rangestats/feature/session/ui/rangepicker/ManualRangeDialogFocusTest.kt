package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class ManualRangeDialogFocusTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `should focus name field when manual dialog opens`() {
        // Given
        val state =
            RangePickerUiModel(
                nearby = RangePickerUiModel.NearbyUiState.Empty,
                manualDialog = RangePickerUiModel.ManualDialogUiModel(),
            )

        // When
        composeRule.setContent {
            RangeStatsTheme {
                RangePickerSheet(state = state, onAction = {})
            }
        }
        composeRule.waitForIdle()

        // Then
        composeRule.onNode(hasSetTextAction() and hasText("Range name")).assertIsFocused()
    }
}
