package pl.kacper.misterski.rangestats.feature.session.ui.new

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
import pl.kacper.misterski.rangestats.core.domain.Constants
import pl.kacper.misterski.rangestats.core.domain.usecase.GetWeaponsUseCase
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.navigation.NavOptions
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.StartSessionUseCase
import pl.kacper.misterski.rangestats.feature.session.ui.RangeSelectedNotifier

class NewSessionViewModel(
    private val getWeaponsUseCase: GetWeaponsUseCase,
    private val startSessionUseCase: StartSessionUseCase,
    private val rangeSelectedNotifier: RangeSelectedNotifier,
    private val navigator: Navigator,
    private val logger: Logger,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(NewSessionUiModel())
    val uiModel: StateFlow<NewSessionUiModel> = _uiModel.asStateFlow()

    fun onAction(action: NewSessionAction) {
        when (action) {
            NewSessionAction.OnStart -> {
                fetchWeapons()
                observeRangeSelection()
            }
            NewSessionAction.LocationClicked -> navigator.navigateTo(AppRoutes.RangePicker)
            is NewSessionAction.WeaponSelected -> selectWeapon(action.weaponName)
            NewSessionAction.IncrementDistance -> changeDistance(Constants.SESSION_DISTANCE_STEP)
            NewSessionAction.DecrementDistance -> changeDistance(-Constants.SESSION_DISTANCE_STEP)
            is NewSessionAction.TargetTypeSelected -> _uiModel.update { it.copy(targetType = action.type) }
            NewSessionAction.OpenSettings ->
                navigator.navigateTo(AppRoutes.Settings, NavOptions(launchSingleTop = true))
            NewSessionAction.StartSession -> startNewSession()
            NewSessionAction.Back -> navigator.back()
        }
    }

    private fun fetchWeapons() {
        viewModelScope.launch {
            getWeaponsUseCase()
                .onEach { weapons ->
                    _uiModel.update { it.copy(weapons = weapons.map { weapon -> weapon.toUiModel() }) }
                }.catch { throwable ->
                    logger.e(TAG, "fetchWeapons", throwable)
                }.collect()
        }
    }

    private fun observeRangeSelection() {
        viewModelScope.launch {
            rangeSelectedNotifier.onRangeSelected
                .onEach { name -> updateLocation(name) }
                .catch { throwable ->
                    logger.e(TAG, "observeRangeSelection", throwable)
                }.collect()
        }
    }

    private fun updateLocation(name: String) {
        _uiModel.update { it.copy(locationName = name, canStart = name.isNotBlank() && it.selectedWeaponName != null) }
    }

    private fun selectWeapon(weaponName: String) {
        _uiModel.update {
            it.copy(selectedWeaponName = weaponName, canStart = it.locationName.isNotBlank() && weaponName.isNotBlank())
        }
    }

    private fun changeDistance(delta: Int) {
        val newDist =
            (_uiModel.value.distanceMeters + delta)
                .coerceIn(Constants.SESSION_DISTANCE_MIN, Constants.SESSION_DISTANCE_MAX)
        _uiModel.update { it.copy(distanceMeters = newDist) }
    }

    private fun startNewSession() {
        val state = _uiModel.value
        val weaponName = state.selectedWeaponName ?: return
        viewModelScope.launch {
            _uiModel.update { it.copy(isLoading = true) }
            startSessionUseCase(
                weaponName = weaponName,
                locationName = state.locationName,
                distanceMeters = state.distanceMeters,
                targetType = state.targetType,
            ).onSuccess { session ->
                _uiModel.update { it.copy(isLoading = false) }
                navigator.navigateTo(
                    AppRoutes.ActiveSession(session.id),
                    NavOptions(popUpTo = AppRoutes.NewSession, popUpToInclusive = true),
                )
            }.onFailure {
                _uiModel.update { it.copy(isLoading = false) }
            }
        }
    }

    private companion object {
        const val TAG = "NewSessionViewModel"
    }
}
