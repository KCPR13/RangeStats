package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

sealed class LicensesAction {
    data object OnStart : LicensesAction()

    data class ToggleExpand(
        val index: Int,
    ) : LicensesAction()

    data object Back : LicensesAction()
}
