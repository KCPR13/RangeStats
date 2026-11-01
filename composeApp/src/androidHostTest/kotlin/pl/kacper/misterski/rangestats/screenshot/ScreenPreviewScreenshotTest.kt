package pl.kacper.misterski.rangestats.screenshot

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import sergio.sastre.composable.preview.scanner.android.AndroidComposablePreviewScanner
import sergio.sastre.composable.preview.scanner.android.AndroidPreviewInfo
import sergio.sastre.composable.preview.scanner.core.preview.ComposablePreview

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xhdpi")
class ScreenPreviewScreenshotTest(
    private val preview: ComposablePreview<AndroidPreviewInfo>,
) {
    @Test
    fun `should capture screen preview`() {
        // Given
        val filePath = "$outputDir/${preview.moduleName()}/${preview.screenName()}.png"

        // When / Then
        captureRoboImage(filePath = filePath) {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                preview()
            }
        }
    }

    companion object {
        const val SCAN_PACKAGE = "pl.kacper.misterski.rangestats.feature"
        private const val OUTPUT_DIR_PROPERTY = "screens.outputDir"
        private val screenFileClassSuffixes = listOf("ScreenKt", "SheetKt", "PageKt")
        private val outputDir: String =
            requireNotNull(System.getProperty(OUTPUT_DIR_PROPERTY)) {
                "System property $OUTPUT_DIR_PROPERTY is not set"
            }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun previews(): List<ComposablePreview<AndroidPreviewInfo>> =
            AndroidComposablePreviewScanner()
                .scanPackageTrees(SCAN_PACKAGE)
                .includePrivatePreviews()
                .getPreviews()
                .filter { preview -> screenFileClassSuffixes.any { preview.declaringClass.endsWith(it) } }
    }
}

private fun ComposablePreview<AndroidPreviewInfo>.moduleName(): String =
    declaringClass
        .removePrefix("${ScreenPreviewScreenshotTest.SCAN_PACKAGE}.")
        .substringBefore('.')

private fun ComposablePreview<AndroidPreviewInfo>.screenName(): String =
    methodName
        .removeSuffix("Preview")
        .replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), "_")
        .lowercase()
