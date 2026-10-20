package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import pl.kacper.misterski.rangestats.core.domain.enums.AppPermission
import pl.kacper.misterski.rangestats.core.domain.enums.PermissionStatus
import pl.kacper.misterski.rangestats.core.domain.exceptions.OverpassUnavailableException
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.core.domain.usecase.CheckPermissionStatusUseCase
import pl.kacper.misterski.rangestats.core.testing.fake.FakeLogger
import pl.kacper.misterski.rangestats.core.testing.fake.FakeNavigator
import pl.kacper.misterski.rangestats.core.testing.fake.FakePermissionRepository
import pl.kacper.misterski.rangestats.core.testing.testDispatcher
import pl.kacper.misterski.rangestats.feature.session.domain.converter.PolishTextNormalizer
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.AddManualRangeUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.FakeLocationRepository
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.FakeRangeRepository
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetCurrentLocationUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetNearbyRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetRecentlyUsedRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.SearchRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.SelectRangeUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.testRange
import pl.kacper.misterski.rangestats.feature.session.ui.RangeSelectedNotifier
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerUiModel.NearbyUiState
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val lodz = Coordinates(lat = 51.76, lon = 19.46)

private class Fixture {
    val rangeRepository = FakeRangeRepository()
    val locationRepository = FakeLocationRepository()
    val permissionRepository = FakePermissionRepository()
    val rangeSelectedNotifier = RangeSelectedNotifier()
    val navigator = FakeNavigator()

    val viewModel =
        RangePickerViewModel(
            getRecentlyUsedRangesUseCase = GetRecentlyUsedRangesUseCase(rangeRepository, testDispatcher),
            getNearbyRangesUseCase = GetNearbyRangesUseCase(rangeRepository, testDispatcher),
            searchRangesUseCase = SearchRangesUseCase(rangeRepository, PolishTextNormalizer(), testDispatcher),
            addManualRangeUseCase = AddManualRangeUseCase(rangeRepository, testDispatcher),
            selectRangeUseCase = SelectRangeUseCase(rangeRepository, testDispatcher),
            checkPermissionStatusUseCase = CheckPermissionStatusUseCase(permissionRepository),
            getCurrentLocationUseCase = GetCurrentLocationUseCase(locationRepository, testDispatcher),
            rangeSelectedNotifier = rangeSelectedNotifier,
            navigator = navigator,
            logger = FakeLogger(),
        )

    fun grantLocation(coordinates: Coordinates = lodz) {
        permissionRepository.statuses[AppPermission.LOCATION] = PermissionStatus.GRANTED
        locationRepository.location = coordinates
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private suspend fun withMainDispatcher(block: suspend () -> Unit) {
    Dispatchers.setMain(testDispatcher)
    try {
        block()
    } finally {
        Dispatchers.resetMain()
    }
}

val RangePickerViewModelTest by testSuite {

    test("search ignores case and Polish diacritics") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.rangeRepository.ranges =
                listOf(
                    testRange(id = "node/1", name = "Strzelnica Łódź"),
                    testRange(id = "node/2", name = "Tor Wschód"),
                )
            fixture.viewModel.onAction(RangePickerAction.OnStart)

            // When
            fixture.viewModel.onAction(RangePickerAction.SearchQueryChanged("STRZELNICA lodz"))
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            val results = fixture.viewModel.uiModel.value.searchResults
            assertEquals(listOf("node/1"), results?.map { it.id })
        }
    }

    test("clearing search query hides search results") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.rangeRepository.ranges = listOf(testRange(id = "node/1", name = "Strzelnica Łódź"))
            fixture.viewModel.onAction(RangePickerAction.OnStart)
            fixture.viewModel.onAction(RangePickerAction.SearchQueryChanged("lodz"))
            testDispatcher.scheduler.advanceUntilIdle()

            // When
            fixture.viewModel.onAction(RangePickerAction.SearchQueryChanged(""))
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            assertNull(fixture.viewModel.uiModel.value.searchResults)
        }
    }

    test("selecting range marks it as used, notifies its name and navigates back") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()

            // When
            fixture.viewModel.onAction(RangePickerAction.RangeSelected(id = "node/1", name = "Strzelnica Łódź"))

            // Then
            assertEquals(listOf("node/1"), fixture.rangeRepository.markedAsUsed)
            assertEquals("Strzelnica Łódź", fixture.rangeSelectedNotifier.onRangeSelected.first())
            assertEquals(1, fixture.navigator.backCallCount)
        }
    }

    test("manual range added without location permission is saved with null coordinates and selected") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.viewModel.onAction(RangePickerAction.OnStart)
            fixture.viewModel.onAction(RangePickerAction.ShowManualDialog)
            fixture.viewModel.onAction(RangePickerAction.ManualNameChanged("Strzelnica pod lasem"))

            // When
            fixture.viewModel.onAction(RangePickerAction.ConfirmManual)

            // Then
            val saved = fixture.rangeRepository.ranges.single()
            assertNull(saved.coordinates)
            assertEquals(listOf(saved.id), fixture.rangeRepository.markedAsUsed)
            assertNull(fixture.viewModel.uiModel.value.manualDialog)
            assertEquals(1, fixture.navigator.backCallCount)
        }
    }

    test("manual dialog is prefilled with current search query") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.viewModel.onAction(RangePickerAction.SearchQueryChanged("Tor Wschód "))

            // When
            fixture.viewModel.onAction(RangePickerAction.ShowManualDialog)

            // Then
            assertEquals(
                "Tor Wschód",
                fixture.viewModel.uiModel.value.manualDialog
                    ?.name,
            )
        }
    }

    test("missing location permission shows NoPermission and still loads recent ranges") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.rangeRepository.ranges = listOf(testRange(id = "manual-1", lastUsedAt = 1L))

            // When
            fixture.viewModel.onAction(RangePickerAction.OnStart)

            // Then
            val state = fixture.viewModel.uiModel.value
            assertEquals(NearbyUiState.NoPermission(isPermanentlyDenied = false), state.nearby)
            assertEquals(listOf("manual-1"), state.recent.map { it.id })
        }
    }

    test("granted permission shows nearby ranges") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.grantLocation()
            fixture.rangeRepository.ranges = listOf(testRange(id = "node/1", distanceMeters = 1250.0))

            // When
            fixture.viewModel.onAction(RangePickerAction.OnStart)

            // Then
            val nearby = assertIs<NearbyUiState.Content>(fixture.viewModel.uiModel.value.nearby)
            assertEquals(
                "1.3",
                nearby.ranges
                    .single()
                    .distance
                    ?.value,
            )
        }
    }

    test("Overpass failure keeps cached nearby ranges and sets refreshFailed") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.grantLocation()
            fixture.rangeRepository.ranges = listOf(testRange(id = "node/1", distanceMeters = 800.0))
            fixture.rangeRepository.nearbyFailure = OverpassUnavailableException("timeout")

            // When
            fixture.viewModel.onAction(RangePickerAction.OnStart)

            // Then
            val state = fixture.viewModel.uiModel.value
            assertTrue(state.refreshFailed)
            val nearby = assertIs<NearbyUiState.Content>(state.nearby)
            assertEquals(listOf("node/1"), nearby.ranges.map { it.id })
        }
    }

    test("granted permission without available location shows LocationUnavailable") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.permissionRepository.statuses[AppPermission.LOCATION] = PermissionStatus.GRANTED

            // When
            fixture.viewModel.onAction(RangePickerAction.OnStart)

            // Then
            assertEquals(NearbyUiState.LocationUnavailable, fixture.viewModel.uiModel.value.nearby)
        }
    }

    test("granting permission from the sheet loads nearby ranges") {
        withMainDispatcher {
            // Given
            val fixture = Fixture()
            fixture.viewModel.onAction(RangePickerAction.OnStart)
            fixture.locationRepository.location = lodz
            fixture.rangeRepository.ranges = listOf(testRange(id = "node/1", distanceMeters = 500.0))

            // When
            fixture.viewModel.onAction(RangePickerAction.LocationPermissionResult(PermissionStatus.GRANTED))

            // Then
            assertIs<NearbyUiState.Content>(fixture.viewModel.uiModel.value.nearby)
        }
    }
}
