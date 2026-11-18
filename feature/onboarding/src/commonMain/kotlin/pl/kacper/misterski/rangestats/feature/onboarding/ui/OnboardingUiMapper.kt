package pl.kacper.misterski.rangestats.feature.onboarding.ui

import pl.kacper.misterski.rangestats.core.domain.converter.UnitConverter
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.models.Weapon
import pl.kacper.misterski.rangestats.core.ui.component.toDistanceUnitSuffixRes
import pl.kacper.misterski.rangestats.core.ui.component.toUiModel

fun Weapon.toUiModel(): OnboardingUiModel.WeaponRowUiModel =
    OnboardingUiModel.WeaponRowUiModel(
        name = name,
        ammoLabel = ammunition.displayLabel,
        icon = type.toUiModel(),
    )

fun UnitSystem.toDistanceDisplayUiModel(
    meters: Int,
    unitConverter: UnitConverter,
): OnboardingUiModel.DistanceDisplayUiModel =
    OnboardingUiModel.DistanceDisplayUiModel(
        value = unitConverter.toDisplay(meters, this),
        min = unitConverter.toDisplay(OnboardingUiModel.MIN_DISTANCE_METERS, this),
        max = unitConverter.toDisplay(OnboardingUiModel.MAX_DISTANCE_METERS, this),
        unitSuffix = toDistanceUnitSuffixRes(),
    )
