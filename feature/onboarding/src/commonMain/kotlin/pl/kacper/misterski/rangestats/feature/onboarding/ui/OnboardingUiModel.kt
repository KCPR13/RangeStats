package pl.kacper.misterski.rangestats.feature.onboarding.ui

import org.jetbrains.compose.resources.StringResource
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.ui.Res
import pl.kacper.misterski.rangestats.core.ui.component.WeaponIconUiModel
import pl.kacper.misterski.rangestats.core.ui.core_unit_suffix_meters

data class OnboardingUiModel(
    val currentPage: OnboardingPage = OnboardingPage.WELCOME,
    val displayName: String = "",
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val defaultDistanceMeters: Int = DEFAULT_DISTANCE_METERS,
    val distanceDisplay: DistanceDisplayUiModel = DistanceDisplayUiModel(),
    val showCameraRequired: Boolean = false,
    val showCameraPermanentlyDenied: Boolean = false,
    val weapons: List<WeaponRowUiModel> = emptyList(),
) {
    data class WeaponRowUiModel(
        val name: String,
        val ammoLabel: String,
        val icon: WeaponIconUiModel,
    )

    data class DistanceDisplayUiModel(
        val value: Int = DEFAULT_DISTANCE_METERS,
        val min: Int = MIN_DISTANCE_METERS,
        val max: Int = MAX_DISTANCE_METERS,
        val unitSuffix: StringResource = Res.string.core_unit_suffix_meters,
    )

    companion object {
        val PAGE_COUNT = OnboardingPage.entries.size
        const val DEFAULT_DISTANCE_METERS = 25
        const val MIN_DISTANCE_METERS = 5
        const val MAX_DISTANCE_METERS = 1000
    }
}
