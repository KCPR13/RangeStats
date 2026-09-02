package pl.kacper.misterski.rangestats.feature.settings.ui

sealed interface WeaponEvent {
    data object RefreshWeapon : WeaponEvent
}
