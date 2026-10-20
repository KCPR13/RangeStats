package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import pl.kacper.misterski.rangestats.core.domain.enums.PermissionStatus

sealed class RangePickerAction {
    data object OnStart : RangePickerAction()

    data class SearchQueryChanged(
        val query: String,
    ) : RangePickerAction()

    data class RangeSelected(
        val id: String,
        val name: String,
    ) : RangePickerAction()

    data class LocationPermissionResult(
        val status: PermissionStatus,
    ) : RangePickerAction()

    data object RetryNearbyClicked : RangePickerAction()

    data object ShowManualDialog : RangePickerAction()

    data class ManualNameChanged(
        val name: String,
    ) : RangePickerAction()

    data object ConfirmManual : RangePickerAction()

    data object DismissManual : RangePickerAction()

    data object Dismiss : RangePickerAction()
}
