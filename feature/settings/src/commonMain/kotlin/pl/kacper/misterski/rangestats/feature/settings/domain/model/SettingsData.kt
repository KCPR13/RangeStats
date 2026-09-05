package pl.kacper.misterski.rangestats.feature.settings.domain.model

import pl.kacper.misterski.rangestats.core.domain.models.UserProfile
import pl.kacper.misterski.rangestats.core.domain.models.Weapon

data class SettingsData(
    val profile: UserProfile,
    val weapons: List<Weapon>,
    val appVersionLabel: String,
)
