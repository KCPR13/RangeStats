package pl.kacper.misterski.rangestats.feature.ballistics.ui.calculator

import pl.kacper.misterski.rangestats.core.ui.component.toggle.TacSegmentedToggleOptionUiModel
import pl.kacper.misterski.rangestats.feature.ballistics.domain.model.BcModel
import rangestats.feature.ballistics.generated.resources.Res
import rangestats.feature.ballistics.generated.resources.ballistics_bc_model_g1
import rangestats.feature.ballistics.generated.resources.ballistics_bc_model_g7
import kotlin.test.Test
import kotlin.test.assertEquals

class BallisticsUiMapperTest {
    @Test
    fun `should select G1 option when G1 is selected`() {
        // Given / When
        val options = bcModelOptionsUiModel(BcModel.G1)

        // Then
        assertEquals(
            listOf(
                TacSegmentedToggleOptionUiModel(Res.string.ballistics_bc_model_g1, true),
                TacSegmentedToggleOptionUiModel(Res.string.ballistics_bc_model_g7, false),
            ),
            options,
        )
    }

    @Test
    fun `should select G7 option when G7 is selected`() {
        // Given / When
        val options = bcModelOptionsUiModel(BcModel.G7)

        // Then
        assertEquals(
            listOf(
                TacSegmentedToggleOptionUiModel(Res.string.ballistics_bc_model_g1, false),
                TacSegmentedToggleOptionUiModel(Res.string.ballistics_bc_model_g7, true),
            ),
            options,
        )
    }
}
