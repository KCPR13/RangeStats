package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import org.jetbrains.compose.resources.StringResource

data class RangePickerUiModel(
    val searchQuery: String = "",
    val recent: List<RangeRowUiModel> = emptyList(),
    val nearby: NearbyUiState = NearbyUiState.Loading,
    val searchResults: List<RangeRowUiModel>? = null,
    val refreshFailed: Boolean = false,
    val manualDialog: ManualDialogUiModel? = null,
) {
    data class RangeRowUiModel(
        val id: String,
        val name: String,
        val distance: DistanceUiModel?,
    )

    data class DistanceUiModel(
        val formatRes: StringResource,
        val value: String,
    )

    data class ManualDialogUiModel(
        val name: String = "",
        val isSaving: Boolean = false,
    ) {
        val isConfirmEnabled: Boolean get() = name.isNotBlank() && !isSaving
    }

    sealed interface NearbyUiState {
        data object Loading : NearbyUiState

        data class NoPermission(
            val isPermanentlyDenied: Boolean,
        ) : NearbyUiState

        data object LocationUnavailable : NearbyUiState

        data object Empty : NearbyUiState

        data class Content(
            val ranges: List<RangeRowUiModel>,
        ) : NearbyUiState
    }
}
