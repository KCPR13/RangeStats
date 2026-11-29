package pl.kacper.misterski.rangestats.feature.ballistics.ui.calculator

import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xhdpi")
class BallisticsScreenInputTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val filledState =
        BallisticsUiModel(
            muzzleVelocity = "800",
            bulletMass = "175",
            ballisticCoefficient = "0.475",
            zeroRange = "100",
            targetDistance = "300",
            scopeHeight = "38",
            isCalculateEnabled = true,
        )

    private fun setScreen() {
        composeRule.setContent {
            RangeStatsTheme {
                BallisticsScreen(
                    state = filledState,
                    onAction = {},
                    onBottomNavigate = {},
                )
            }
        }
    }

    @Test
    fun `should use decimal keyboard for every numeric input`() {
        // Given
        setScreen()
        val fieldNames =
            listOf("muzzle velocity", "bullet mass", "BC", "zero range", "target distance", "scope height")
        val offenders = mutableListOf<String>()

        // When
        fieldNames.forEachIndexed { index, name ->
            val field = composeRule.onAllNodes(hasSetTextAction())[index]
            field.performScrollTo()
            field.performClick()
            composeRule.waitForIdle()
            val editorInfo = EditorInfo()
            findComposeView(composeRule.activity.window.decorView).onCreateInputConnection(editorInfo)
            val isDecimal =
                editorInfo.inputType and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_NUMBER &&
                    editorInfo.inputType and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0
            if (!isDecimal) offenders += "$name (inputType=${editorInfo.inputType})"
        }

        // Then
        assertEquals(emptyList<String>(), offenders, "Fields without KeyboardType.Decimal")
    }

    @Test
    fun `should clear focus when calculate button is clicked`() {
        // Given
        setScreen()
        val targetDistance = composeRule.onAllNodes(hasSetTextAction())[TARGET_DISTANCE_INDEX]
        targetDistance.performScrollTo()
        targetDistance.performClick()
        targetDistance.assertIsFocused()

        // When
        composeRule.onNodeWithText("CALCULATE").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Then
        targetDistance.assertIsNotFocused()
    }

    private fun findComposeView(root: View): View {
        if (root.javaClass.simpleName == "AndroidComposeView") return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                runCatching { findComposeView(root.getChildAt(i)) }.getOrNull()?.let { return it }
            }
        }
        error("AndroidComposeView not found")
    }

    private companion object {
        const val TARGET_DISTANCE_INDEX = 4
    }
}
