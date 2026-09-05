package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.GetLicensesUseCase

class LicensesViewModel(
    private val getLicensesUseCase: GetLicensesUseCase,
    private val navigator: Navigator,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(LicensesUiModel())
    val uiModel: StateFlow<LicensesUiModel> = _uiModel.asStateFlow()

    fun onAction(action: LicensesAction) {
        when (action) {
            LicensesAction.OnStart -> fetchData()
            is LicensesAction.ToggleExpand -> toggleExpand(action.index)
            LicensesAction.Back -> navigator.back()
        }
    }

    private fun fetchData() {
        viewModelScope.launch {
            _uiModel.update { it.copy(isLoading = true) }
            val libraries = getLicensesUseCase().catch { emit(emptyList()) }.first()
            _uiModel.update {
                it.copy(isLoading = false, libraries = libraries.map { library -> library.toUiModel() })
            }
        }
    }

    private fun toggleExpand(index: Int) {
        _uiModel.update { model ->
            val updated =
                model.libraries.mapIndexed { i, library ->
                    if (i == index) library.copy(isExpanded = !library.isExpanded) else library
                }
            model.copy(libraries = updated)
        }
    }
}
