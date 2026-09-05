package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

data class LicensesUiModel(
    val isLoading: Boolean = false,
    val libraries: List<LibraryUiModel> = emptyList(),
) {
    data class LibraryUiModel(
        val name: String,
        val licenses: List<LicenseUiModel>,
        val isExpanded: Boolean = false,
    ) {
        data class LicenseUiModel(
            val name: String,
            val content: String?,
        )
    }
}
