package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.GetLicensesUseCase

class LicensesViewModel(
    private val getLicensesUseCase: GetLicensesUseCase,
    private val navigator: Navigator,
    private val logger: Logger,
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
            getLicensesUseCase()
                .onEach { libraries ->
                    _uiModel.update {
                        it.copy(isLoading = false, libraries = libraries.map { library -> library.toUiModel() })
                    }
                }.catch { throwable ->
                    logger.e(TAG, "fetchData", throwable)
                    _uiModel.update { it.copy(isLoading = false, libraries = emptyList()) }
                }.collect()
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

    private companion object {
        const val TAG = "LicensesViewModel"
    }
}
