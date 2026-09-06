package pl.kacper.misterski.rangestats.feature.settings.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.kacper.misterski.rangestats.core.domain.Constants
import pl.kacper.misterski.rangestats.core.domain.converter.UnitConverter
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.usecase.DeleteWeaponUseCase
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.FetchSettingsDataUseCase
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.UpdateUserProfileUseCase
import pl.kacper.misterski.rangestats.feature.settings.ui.WeaponAddedNotifier
import kotlin.time.Duration.Companion.milliseconds

class SettingsViewModel(
    private val fetchSettingsDataUseCase: FetchSettingsDataUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val deleteWeaponUseCase: DeleteWeaponUseCase,
    private val unitConverter: UnitConverter,
    private val navigator: Navigator,
    private val weaponAddedNotifier: WeaponAddedNotifier,
    private val logger: Logger,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(SettingsUiModel())
    val uiModel: StateFlow<SettingsUiModel> = _uiModel.asStateFlow()

    private var persistDistanceJob: Job? = null

    init {
        viewModelScope.launch {
            weaponAddedNotifier.onWeaponAdded.collect { fetchData() }
        }
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.IncrementDistance -> updateDistance(Constants.SESSION_DISTANCE_STEP)
            SettingsAction.DecrementDistance -> updateDistance(-Constants.SESSION_DISTANCE_STEP)
            SettingsAction.ShowDistanceEditDialog -> showDistanceEditDialog()
            SettingsAction.HideDistanceEditDialog -> hideDistanceEditDialog()
            is SettingsAction.DistanceInputChanged -> updateDistanceInput(action.text)
            SettingsAction.ConfirmDistanceInput -> confirmDistanceInput()
            is SettingsAction.UnitSystemChanged -> updateUnits(action.index)
            SettingsAction.OnStart -> fetchData()
            is SettingsAction.DeleteWeapon -> deleteWeapon(action.name)
            SettingsAction.AddWeapon -> navigator.navigateTo(AppRoutes.AddWeapon)
            SettingsAction.OpenLicenses -> navigator.navigateTo(AppRoutes.Licenses)
            is SettingsAction.OnBottomNavigate -> navigator.navigateToBottomNav(action.destination)
        }
    }

    private fun fetchData() {
        viewModelScope.launch {
            _uiModel.update { it.copy(isLoading = true) }
            fetchSettingsDataUseCase()
                .onEach { data ->
                    val distanceDisplay = data.profile.toDistanceDisplayUiModel(unitConverter)
                    val unitOptions = unitOptionsUiModel(data.profile.units)
                    _uiModel.update {
                        it.copy(
                            isLoading = false,
                            profile = data.profile,
                            weapons = data.weapons.map { weapon -> weapon.toUiModel() },
                            distanceDisplay = distanceDisplay,
                            unitOptions = unitOptions,
                            appVersionLabel = data.appVersionLabel,
                        )
                    }
                }.catch { throwable ->
                    logger.e(TAG, "fetchData", throwable)
                    _uiModel.update { it.copy(isLoading = false) }
                }.collect()
        }
    }

    private fun updateDistance(deltaInCurrentUnit: Int) {
        val display = _uiModel.value.distanceDisplay
        val units = _uiModel.value.profile.units
        val newDisplayValue = (display.value + deltaInCurrentUnit).coerceIn(display.min, display.max)
        val newMeters =
            unitConverter
                .toMeters(newDisplayValue, units)
                .coerceIn(Constants.SESSION_DISTANCE_MIN, Constants.SESSION_DISTANCE_MAX)
        applyDistance(newMeters)
    }

    private fun showDistanceEditDialog() {
        val currentText =
            _uiModel.value.distanceDisplay.value
                .toString()
        _uiModel.update {
            it.copy(
                distanceEdit =
                    it.distanceEdit.copy(
                        isVisible = true,
                        inputText = currentText,
                        isInputValid = true,
                    ),
            )
        }
    }

    private fun hideDistanceEditDialog() {
        _uiModel.update { it.copy(distanceEdit = it.distanceEdit.copy(isVisible = false)) }
    }

    private fun updateDistanceInput(text: String) {
        val digitsOnly = text.filter { it.isDigit() }
        val parsed = digitsOnly.toIntOrNull()
        val display = _uiModel.value.distanceDisplay
        val isValid = parsed != null && parsed in display.min..display.max
        _uiModel.update {
            it.copy(distanceEdit = it.distanceEdit.copy(inputText = digitsOnly, isInputValid = isValid))
        }
    }

    private fun confirmDistanceInput() {
        val parsedDisplay =
            _uiModel.value.distanceEdit.inputText
                .toIntOrNull() ?: return
        val units = _uiModel.value.profile.units
        val newMeters =
            unitConverter
                .toMeters(parsedDisplay, units)
                .coerceIn(Constants.SESSION_DISTANCE_MIN, Constants.SESSION_DISTANCE_MAX)
        applyDistance(newMeters)
        hideDistanceEditDialog()
    }

    private fun applyDistance(newDistance: Int) {
        val updatedProfile = _uiModel.value.profile.copy(defaultDistanceMeters = newDistance)
        val updatedDisplay = updatedProfile.toDistanceDisplayUiModel(unitConverter)
        _uiModel.update { it.copy(profile = updatedProfile, distanceDisplay = updatedDisplay) }
        persistDistanceJob?.cancel()
        persistDistanceJob =
            viewModelScope.launch {
                delay(PERSIST_DEBOUNCE_MS.milliseconds)
                updateUserProfileUseCase(updatedProfile)
                    .catch { throwable -> logger.e(TAG, "applyDistance", throwable) }
                    .collect()
            }
    }

    private fun updateUnits(index: Int) {
        val units = UnitSystem.entries.getOrNull(index) ?: return
        val updatedProfile = _uiModel.value.profile.copy(units = units)
        val updatedDisplay = updatedProfile.toDistanceDisplayUiModel(unitConverter)
        viewModelScope.launch {
            val unitOptions = unitOptionsUiModel(units)
            _uiModel.update {
                it.copy(profile = updatedProfile, distanceDisplay = updatedDisplay, unitOptions = unitOptions)
            }
            updateUserProfileUseCase(updatedProfile)
                .catch { throwable -> logger.e(TAG, "updateUnits", throwable) }
                .collect()
        }
    }

    private fun deleteWeapon(name: String) {
        viewModelScope.launch {
            deleteWeaponUseCase(name)
                .catch { throwable -> logger.e(TAG, "deleteWeapon", throwable) }
                .collect()
            fetchData()
        }
    }

    private companion object {
        const val TAG = "SettingsViewModel"
        const val PERSIST_DEBOUNCE_MS = 300L
    }
}
