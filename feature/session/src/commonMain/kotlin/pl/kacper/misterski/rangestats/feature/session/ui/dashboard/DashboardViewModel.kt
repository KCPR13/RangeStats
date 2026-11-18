package pl.kacper.misterski.rangestats.feature.session.ui.dashboard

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
import pl.kacper.misterski.rangestats.core.domain.usecase.GetUserProfileUseCase
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.navigation.Navigator

class DashboardViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val navigator: Navigator,
    private val logger: Logger,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(DashboardUiModel())
    val uiModel: StateFlow<DashboardUiModel> = _uiModel.asStateFlow()

    fun onAction(action: DashboardAction) {
        when (action) {
            DashboardAction.OnStart -> fetchProfile()
            DashboardAction.OpenHistory -> navigator.navigateTo(AppRoutes.History)
            is DashboardAction.OnBottomNavigate -> navigator.navigateToBottomNav(action.destination)
        }
    }

    private fun fetchProfile() {
        viewModelScope.launch {
            getUserProfileUseCase()
                .onEach { profile ->
                    _uiModel.update { it.copy(displayName = profile.displayName.trim()) }
                }.catch { throwable ->
                    logger.e(TAG, "fetchProfile", throwable)
                }.collect()
        }
    }

    private companion object {
        const val TAG = "DashboardViewModel"
    }
}
