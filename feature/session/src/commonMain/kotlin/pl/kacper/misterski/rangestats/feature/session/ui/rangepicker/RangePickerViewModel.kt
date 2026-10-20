package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.kacper.misterski.rangestats.core.domain.enums.AppPermission
import pl.kacper.misterski.rangestats.core.domain.enums.PermissionStatus
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.core.domain.usecase.CheckPermissionStatusUseCase
import pl.kacper.misterski.rangestats.core.logging.Logger
import pl.kacper.misterski.rangestats.core.navigation.Navigator
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.AddManualRangeUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetCurrentLocationUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetNearbyRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetRecentlyUsedRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.SearchRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.SelectRangeUseCase
import pl.kacper.misterski.rangestats.feature.session.ui.RangeSelectedNotifier
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerUiModel.ManualDialogUiModel
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerUiModel.NearbyUiState

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@Suppress("LongParameterList")
class RangePickerViewModel(
    private val getRecentlyUsedRangesUseCase: GetRecentlyUsedRangesUseCase,
    private val getNearbyRangesUseCase: GetNearbyRangesUseCase,
    private val searchRangesUseCase: SearchRangesUseCase,
    private val addManualRangeUseCase: AddManualRangeUseCase,
    private val selectRangeUseCase: SelectRangeUseCase,
    private val checkPermissionStatusUseCase: CheckPermissionStatusUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val rangeSelectedNotifier: RangeSelectedNotifier,
    private val navigator: Navigator,
    private val logger: Logger,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(RangePickerUiModel())
    val uiModel: StateFlow<RangePickerUiModel> = _uiModel.asStateFlow()

    private val userCoordinates = MutableStateFlow<Coordinates?>(null)
    private val searchQuery = MutableStateFlow("")
    private val nearbyRequests = MutableSharedFlow<Coordinates>(replay = 1)

    fun onAction(action: RangePickerAction) {
        when (action) {
            RangePickerAction.OnStart -> {
                observeRecent()
                observeNearby()
                observeSearch()
                checkLocationPermission()
            }
            is RangePickerAction.SearchQueryChanged -> {
                _uiModel.update { it.copy(searchQuery = action.query) }
                searchQuery.update { action.query }
            }
            is RangePickerAction.RangeSelected -> selectRange(action.id, action.name)
            is RangePickerAction.LocationPermissionResult -> handlePermissionStatus(action.status)
            RangePickerAction.RetryNearbyClicked -> userCoordinates.value?.let(nearbyRequests::tryEmit)
            RangePickerAction.ShowManualDialog ->
                _uiModel.update { it.copy(manualDialog = ManualDialogUiModel(name = it.searchQuery.trim())) }
            is RangePickerAction.ManualNameChanged ->
                _uiModel.update { it.copy(manualDialog = it.manualDialog?.copy(name = action.name)) }
            RangePickerAction.ConfirmManual -> addManualRange()
            RangePickerAction.DismissManual -> _uiModel.update { it.copy(manualDialog = null) }
            RangePickerAction.Dismiss -> navigator.back()
        }
    }

    private fun checkLocationPermission() {
        viewModelScope.launch {
            handlePermissionStatus(checkPermissionStatusUseCase(AppPermission.LOCATION))
        }
    }

    private fun handlePermissionStatus(status: PermissionStatus) {
        if (status == PermissionStatus.GRANTED) {
            loadLocation()
        } else {
            _uiModel.update {
                it.copy(nearby = NearbyUiState.NoPermission(status == PermissionStatus.PERMANENTLY_DENIED))
            }
        }
    }

    private fun loadLocation() {
        _uiModel.update { it.copy(nearby = NearbyUiState.Loading) }
        viewModelScope.launch {
            getCurrentLocationUseCase()
                .onEach { coordinates ->
                    userCoordinates.update { coordinates }
                    if (coordinates == null) {
                        _uiModel.update { it.copy(nearby = NearbyUiState.LocationUnavailable) }
                    } else {
                        nearbyRequests.emit(coordinates)
                    }
                }.catch { throwable ->
                    logger.e(TAG, "loadLocation", throwable)
                    _uiModel.update { it.copy(nearby = NearbyUiState.LocationUnavailable) }
                }.collect()
        }
    }

    private fun observeRecent() {
        viewModelScope.launch {
            userCoordinates
                .flatMapLatest { coordinates ->
                    getRecentlyUsedRangesUseCase(coordinates).catch { throwable ->
                        logger.e(TAG, "observeRecent", throwable)
                    }
                }.onEach { ranges ->
                    _uiModel.update { it.copy(recent = ranges.map { range -> range.toUiModel() }) }
                }.collect()
        }
    }

    private fun observeNearby() {
        viewModelScope.launch {
            nearbyRequests
                .flatMapLatest { coordinates ->
                    getNearbyRangesUseCase(coordinates)
                        .onStart { _uiModel.update { it.copy(refreshFailed = false) } }
                        .onEach { ranges -> _uiModel.update { it.copy(nearby = ranges.toNearbyUiState()) } }
                        .catch { throwable ->
                            logger.e(TAG, "observeNearby", throwable)
                            _uiModel.update {
                                it.copy(
                                    refreshFailed = true,
                                    nearby = if (it.nearby is NearbyUiState.Loading) NearbyUiState.Empty else it.nearby,
                                )
                            }
                        }
                }.collect()
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            combine(searchQuery.debounce(SEARCH_DEBOUNCE_MS), userCoordinates) { query, coordinates ->
                query to coordinates
            }.flatMapLatest { (query, coordinates) ->
                if (query.isBlank()) {
                    flowOf(null)
                } else {
                    searchRangesUseCase(query, coordinates).catch { throwable ->
                        logger.e(TAG, "observeSearch", throwable)
                    }
                }
            }.onEach { ranges ->
                _uiModel.update { it.copy(searchResults = ranges?.map { range -> range.toUiModel() }) }
            }.collect()
        }
    }

    private fun selectRange(
        id: String,
        name: String,
    ) {
        viewModelScope.launch {
            selectRangeUseCase(id)
                .catch { throwable ->
                    logger.e(TAG, "selectRange", throwable)
                    emit(Unit)
                }.onEach {
                    rangeSelectedNotifier.notify(name)
                    navigator.back()
                }.collect()
        }
    }

    private fun addManualRange() {
        val dialog = _uiModel.value.manualDialog ?: return
        if (!dialog.isConfirmEnabled) return
        _uiModel.update { it.copy(manualDialog = dialog.copy(isSaving = true)) }
        viewModelScope.launch {
            addManualRangeUseCase(dialog.name, userCoordinates.value)
                .onEach { range ->
                    _uiModel.update { it.copy(manualDialog = null) }
                    selectRange(range.id, range.name)
                }.catch { throwable ->
                    logger.e(TAG, "addManualRange", throwable)
                    _uiModel.update { it.copy(manualDialog = it.manualDialog?.copy(isSaving = false)) }
                }.collect()
        }
    }

    private companion object {
        const val TAG = "RangePickerViewModel"
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
