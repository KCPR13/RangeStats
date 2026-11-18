package pl.kacper.misterski.rangestats.feature.onboarding.ui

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
import pl.kacper.misterski.rangestats.core.domain.converter.UnitConverter
import pl.kacper.misterski.rangestats.core.domain.enums.AppPermission
import pl.kacper.misterski.rangestats.core.domain.enums.PermissionStatus
import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.models.UserProfile
import pl.kacper.misterski.rangestats.core.domain.usecase.CheckPermissionStatusUseCase
import pl.kacper.misterski.rangestats.core.domain.usecase.GetWeaponsUseCase
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.navigation.NavOptions
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.feature.onboarding.domain.usecase.CompleteOnboardingUseCase

class OnboardingViewModel(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val checkPermissionStatusUseCase: CheckPermissionStatusUseCase,
    private val getWeaponsUseCase: GetWeaponsUseCase,
    private val unitConverter: UnitConverter,
    private val navigator: Navigator,
    private val logger: Logger,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(OnboardingUiModel())
    val uiModel: StateFlow<OnboardingUiModel> = _uiModel.asStateFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            is OnboardingAction.NextPage -> advancePage()
            is OnboardingAction.Skip -> complete()
            is OnboardingAction.Complete -> complete()
            is OnboardingAction.UpdateDisplayName -> _uiModel.update { it.copy(displayName = action.name) }
            is OnboardingAction.SelectUnitSystem -> selectUnitSystem(action.system)
            OnboardingAction.DecrementDistance -> stepDistance(-DISTANCE_STEP)
            OnboardingAction.IncrementDistance -> stepDistance(DISTANCE_STEP)
            OnboardingAction.AddNewWeapon -> navigator.navigateTo(AppRoutes.AddWeapon)
            is OnboardingAction.CameraPermissionResult -> handleCameraResult(action.status)
            is OnboardingAction.LocationPermissionResult -> handleLocationResult()
        }
    }

    private fun handleCameraResult(status: PermissionStatus) {
        when (status) {
            PermissionStatus.GRANTED -> advancePage()
            PermissionStatus.PERMANENTLY_DENIED ->
                _uiModel.update {
                    it.copy(showCameraRequired = true, showCameraPermanentlyDenied = true)
                }

            else ->
                _uiModel.update {
                    it.copy(
                        showCameraRequired = true,
                        showCameraPermanentlyDenied = false,
                    )
                }
        }
    }

    private fun handleLocationResult() {
        advancePage()
    }

    private fun selectUnitSystem(system: UnitSystem) {
        _uiModel.update {
            it.copy(
                unitSystem = system,
                distanceDisplay = system.toDistanceDisplayUiModel(it.defaultDistanceMeters, unitConverter),
            )
        }
    }

    private fun stepDistance(step: Int) {
        _uiModel.update {
            val display = it.distanceDisplay
            val newDisplayValue = (display.value + step).coerceIn(display.min, display.max)
            val newMeters = unitConverter.toMeters(newDisplayValue, it.unitSystem)
            it.copy(
                defaultDistanceMeters = newMeters,
                distanceDisplay = it.unitSystem.toDistanceDisplayUiModel(newMeters, unitConverter),
            )
        }
    }

    private fun advancePage() {
        val entries = OnboardingPage.entries
        val current = _uiModel.value.currentPage
        val nextIndex = current.ordinal.plus(1)

        if (nextIndex < entries.size) {
            val newPage = entries[nextIndex]
            _uiModel.update { it.copy(currentPage = newPage) }
            checkIfPermissionAlreadyGranted(newPage)
            if (newPage == OnboardingPage.ARSENAL) loadWeapons()
        } else {
            complete()
        }
    }

    fun checkCameraPermission() {
        if (_uiModel.value.currentPage != OnboardingPage.CAMERA) return
        checkIfPermissionAlreadyGranted(OnboardingPage.CAMERA)
    }

    fun refreshArsenal() {
        if (_uiModel.value.currentPage != OnboardingPage.ARSENAL) return
        loadWeapons()
    }

    private fun loadWeapons() {
        viewModelScope.launch {
            getWeaponsUseCase()
                .onEach { weapons ->
                    _uiModel.update { it.copy(weapons = weapons.map { weapon -> weapon.toUiModel() }) }
                }.catch { throwable ->
                    logger.e(TAG, "loadWeapons", throwable)
                    _uiModel.update { it.copy(weapons = emptyList()) }
                }.collect()
        }
    }

    private fun checkIfPermissionAlreadyGranted(page: OnboardingPage) {
        val permission =
            when (page) {
                OnboardingPage.CAMERA -> AppPermission.CAMERA
                OnboardingPage.LOCATION -> AppPermission.LOCATION
                else -> return
            }
        viewModelScope.launch {
            if (checkPermissionStatusUseCase(permission) == PermissionStatus.GRANTED) {
                advancePage()
            }
        }
    }

    private fun complete() {
        val state = _uiModel.value
        viewModelScope.launch {
            completeOnboardingUseCase(
                UserProfile(
                    displayName = state.displayName,
                    units = state.unitSystem,
                    defaultDistanceMeters = state.defaultDistanceMeters,
                ),
            )
            navigator.navigateTo(
                AppRoutes.Dashboard,
                NavOptions(popUpTo = AppRoutes.Onboarding, popUpToInclusive = true),
            )
        }
    }

    private companion object {
        const val TAG = "OnboardingViewModel"
        const val DISTANCE_STEP = 5
    }
}
