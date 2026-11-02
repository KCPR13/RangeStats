package pl.kacper.misterski.rangestats.feature.settings.ui.settings

import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.ui.component.toggle.TacSegmentedToggleOptionUiModel
import rangestats.feature.settings.generated.resources.Res
import rangestats.feature.settings.generated.resources.settings_imperial
import rangestats.feature.settings.generated.resources.settings_metric
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsUiMapperTest {
    @Test
    fun `should select metric option when metric is selected`() {
        // Given / When
        val options = unitOptionsUiModel(UnitSystem.METRIC)

        // Then
        assertEquals(
            listOf(
                TacSegmentedToggleOptionUiModel(Res.string.settings_metric, true),
                TacSegmentedToggleOptionUiModel(Res.string.settings_imperial, false),
            ),
            options,
        )
    }

    @Test
    fun `should select imperial option when imperial is selected`() {
        // Given / When
        val options = unitOptionsUiModel(UnitSystem.IMPERIAL)

        // Then
        assertEquals(
            listOf(
                TacSegmentedToggleOptionUiModel(Res.string.settings_metric, false),
                TacSegmentedToggleOptionUiModel(Res.string.settings_imperial, true),
            ),
            options,
        )
    }
}
