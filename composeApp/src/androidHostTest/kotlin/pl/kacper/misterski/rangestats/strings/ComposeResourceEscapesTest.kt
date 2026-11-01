package pl.kacper.misterski.rangestats.strings

import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import rangestats.feature.history.generated.resources.Res as HistoryRes
import rangestats.feature.history.generated.resources.common_percent_format as history_common_percent_format
import rangestats.feature.history.generated.resources.history_session_score_format
import rangestats.feature.onboarding.generated.resources.Res as OnboardingRes
import rangestats.feature.onboarding.generated.resources.onboarding_btn_start
import rangestats.feature.onboarding.generated.resources.onboarding_camera_required_desc
import rangestats.feature.session.generated.resources.Res as SessionRes
import rangestats.feature.session.generated.resources.common_percent_format as session_common_percent_format
import rangestats.feature.session.generated.resources.range_picker_location_unavailable
import rangestats.feature.session.generated.resources.range_picker_manual_hint
import rangestats.feature.session.generated.resources.range_picker_refresh_failed

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ComposeResourceEscapesTest {
    @Test
    fun `should render single percent sign in history common_percent_format`() {
        // Given
        val score = 87

        // When
        val actual = runBlocking { getString(HistoryRes.string.history_common_percent_format, score) }

        // Then
        assertEquals("87%", actual)
    }

    @Test
    fun `should render single percent sign in history_session_score_format`() {
        // Given
        val score = 87

        // When
        val actual = runBlocking { getString(HistoryRes.string.history_session_score_format, score) }

        // Then
        assertEquals("87%", actual)
    }

    @Test
    fun `should render single percent sign in session common_percent_format`() {
        // Given
        val score = 87

        // When
        val actual = runBlocking { getString(SessionRes.string.session_common_percent_format, score) }

        // Then
        assertEquals("87%", actual)
    }

    @Test
    fun `should render apostrophe without backslash in onboarding_btn_start`() {
        // Given / When
        val actual = runBlocking { getString(OnboardingRes.string.onboarding_btn_start) }

        // Then
        assertEquals("Let's start", actual)
    }

    @Test
    fun `should render apostrophe without backslash in onboarding_camera_required_desc`() {
        // Given / When
        val actual = runBlocking { getString(OnboardingRes.string.onboarding_camera_required_desc) }

        // Then
        assertEquals("You can't use RangeStats without this permission.", actual)
    }

    @Test
    fun `should render apostrophe without backslash in range_picker_location_unavailable`() {
        // Given / When
        val actual = runBlocking { getString(SessionRes.string.range_picker_location_unavailable) }

        // Then
        assertEquals("Couldn't determine your location", actual)
    }

    @Test
    fun `should render apostrophe without backslash in range_picker_refresh_failed`() {
        // Given / When
        val actual = runBlocking { getString(SessionRes.string.range_picker_refresh_failed) }

        // Then
        assertEquals("Couldn't refresh nearby ranges", actual)
    }

    @Test
    fun `should render apostrophe without backslash in range_picker_manual_hint`() {
        // Given / When
        val actual = runBlocking { getString(SessionRes.string.range_picker_manual_hint) }

        // Then
        assertEquals("Don't see your range?", actual)
    }
}
