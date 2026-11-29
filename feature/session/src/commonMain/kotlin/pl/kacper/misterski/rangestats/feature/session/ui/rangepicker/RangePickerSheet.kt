package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.ui.component.TacDialog
import pl.kacper.misterski.rangestats.core.ui.component.TacTextField
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgPanel
import pl.kacper.misterski.rangestats.core.ui.theme.TacBorder
import pl.kacper.misterski.rangestats.core.ui.util.rememberLocationPermissionRequester
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerUiModel.NearbyUiState
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerUiModel.RangeRowUiModel
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.InfoText
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.LinkText
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.ManualAddRow
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.RangeRow
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.RefreshFailedBanner
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.SectionLabel
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components.SheetHeader
import rangestats.feature.session.generated.resources.Res
import rangestats.feature.session.generated.resources.range_picker_location_enable
import rangestats.feature.session.generated.resources.range_picker_location_permission_denied
import rangestats.feature.session.generated.resources.range_picker_location_permission_info
import rangestats.feature.session.generated.resources.range_picker_location_unavailable
import rangestats.feature.session.generated.resources.range_picker_manual_dialog_cancel
import rangestats.feature.session.generated.resources.range_picker_manual_dialog_confirm
import rangestats.feature.session.generated.resources.range_picker_manual_dialog_placeholder
import rangestats.feature.session.generated.resources.range_picker_manual_dialog_title
import rangestats.feature.session.generated.resources.range_picker_nearby_empty
import rangestats.feature.session.generated.resources.range_picker_nearby_label
import rangestats.feature.session.generated.resources.range_picker_recent_label
import rangestats.feature.session.generated.resources.range_picker_search_no_results
import rangestats.feature.session.generated.resources.range_picker_search_placeholder
import rangestats.feature.session.generated.resources.range_picker_search_results_label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RangePickerSheet(
    state: RangePickerUiModel,
    onAction: (RangePickerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        onAction(RangePickerAction.OnStart)
    }

    ModalBottomSheet(
        onDismissRequest = { onAction(RangePickerAction.Dismiss) },
        sheetState = sheetState,
        containerColor = TacBgPanel,
        modifier = modifier,
    ) {
        RangePickerContent(state = state, onAction = onAction)
    }

    state.manualDialog?.let { dialog ->
        ManualRangeDialog(dialog = dialog, onAction = onAction)
    }
}

@Composable
private fun RangePickerContent(
    state: RangePickerUiModel,
    onAction: (RangePickerAction) -> Unit,
) {
    val requestLocationPermission =
        rememberLocationPermissionRequester { status ->
            onAction(RangePickerAction.LocationPermissionResult(status))
        }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = Dimen.dp20),
        verticalArrangement = Arrangement.spacedBy(Dimen.dp16),
    ) {
        SheetHeader(onClose = { onAction(RangePickerAction.Dismiss) })
        TacTextField(
            value = state.searchQuery,
            onValueChange = { onAction(RangePickerAction.SearchQueryChanged(it)) },
            placeholder = stringResource(Res.string.range_picker_search_placeholder),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimen.dp8),
        ) {
            val searchResults = state.searchResults
            if (searchResults != null) {
                searchResultsSection(searchResults = searchResults, onAction = onAction)
            } else {
                recentSection(recent = state.recent, onAction = onAction)
                nearbySection(
                    nearby = state.nearby,
                    refreshFailed = state.refreshFailed,
                    onAction = onAction,
                    onRequestPermission = requestLocationPermission,
                )
            }
        }
        HorizontalDivider(color = TacBorder, thickness = Dimen.dp1)
        ManualAddRow(onClick = { onAction(RangePickerAction.ShowManualDialog) })
    }
}

private fun LazyListScope.searchResultsSection(
    searchResults: List<RangeRowUiModel>,
    onAction: (RangePickerAction) -> Unit,
) {
    item { SectionLabel(text = stringResource(Res.string.range_picker_search_results_label)) }
    if (searchResults.isEmpty()) {
        item { InfoText(text = stringResource(Res.string.range_picker_search_no_results)) }
    } else {
        rangeRows(section = RangeListSection.SEARCH, ranges = searchResults, onAction = onAction)
    }
}

private fun LazyListScope.recentSection(
    recent: List<RangeRowUiModel>,
    onAction: (RangePickerAction) -> Unit,
) {
    if (recent.isEmpty()) return
    item { SectionLabel(text = stringResource(Res.string.range_picker_recent_label)) }
    rangeRows(section = RangeListSection.RECENT, ranges = recent, onAction = onAction)
    item { HorizontalDivider(color = TacBorder, thickness = Dimen.dp1) }
}

private fun LazyListScope.nearbySection(
    nearby: NearbyUiState,
    refreshFailed: Boolean,
    onAction: (RangePickerAction) -> Unit,
    onRequestPermission: () -> Unit,
) {
    item { SectionLabel(text = stringResource(Res.string.range_picker_nearby_label)) }
    if (refreshFailed) {
        item { RefreshFailedBanner(onRetry = { onAction(RangePickerAction.RetryNearbyClicked) }) }
    }
    when (nearby) {
        NearbyUiState.Loading ->
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TacAccent, modifier = Modifier.size(Dimen.dp24))
                }
            }

        is NearbyUiState.NoPermission ->
            item {
                if (nearby.isPermanentlyDenied) {
                    InfoText(text = stringResource(Res.string.range_picker_location_permission_denied))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimen.dp8)) {
                        InfoText(text = stringResource(Res.string.range_picker_location_permission_info))
                        LinkText(
                            text = stringResource(Res.string.range_picker_location_enable),
                            onClick = onRequestPermission,
                        )
                    }
                }
            }

        NearbyUiState.LocationUnavailable ->
            item { InfoText(text = stringResource(Res.string.range_picker_location_unavailable)) }

        NearbyUiState.Empty ->
            item { InfoText(text = stringResource(Res.string.range_picker_nearby_empty)) }

        is NearbyUiState.Content ->
            rangeRows(section = RangeListSection.NEARBY, ranges = nearby.ranges, onAction = onAction)
    }
}

private fun LazyListScope.rangeRows(
    section: RangeListSection,
    ranges: List<RangeRowUiModel>,
    onAction: (RangePickerAction) -> Unit,
) {
    items(ranges, key = { "${section.name}-${it.id}" }) { range ->
        RangeRow(
            range = range,
            onClick = { onAction(RangePickerAction.RangeSelected(range.id, range.name)) },
        )
    }
}

@Composable
private fun ManualRangeDialog(
    dialog: RangePickerUiModel.ManualDialogUiModel,
    onAction: (RangePickerAction) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    TacDialog(
        title = stringResource(Res.string.range_picker_manual_dialog_title),
        onDismiss = { onAction(RangePickerAction.DismissManual) },
        onConfirm = { onAction(RangePickerAction.ConfirmManual) },
        confirmLabel = stringResource(Res.string.range_picker_manual_dialog_confirm),
        dismissLabel = stringResource(Res.string.range_picker_manual_dialog_cancel),
        confirmEnabled = dialog.isConfirmEnabled,
    ) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
        TacTextField(
            value = dialog.name,
            onValueChange = { onAction(RangePickerAction.ManualNameChanged(it)) },
            modifier = Modifier.focusRequester(focusRequester),
            placeholder = stringResource(Res.string.range_picker_manual_dialog_placeholder),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
    }
}

@Preview
@Composable
private fun RangePickerContentPreview() {
    RangeStatsTheme {
        Box(modifier = Modifier.background(TacBgPanel)) {
            RangePickerContent(
                state =
                    RangePickerUiModel(
                        recent = listOf(RangeRowUiModel("manual-1", "Strzelnica pod lasem", null)),
                        nearby =
                            NearbyUiState.Content(
                                listOf(
                                    RangeRowUiModel("node/1", "Strzelnica LOK Łódź", null),
                                    RangeRowUiModel("way/2", "Tor Wschód", null),
                                ),
                            ),
                        refreshFailed = true,
                    ),
                onAction = {},
            )
        }
    }
}

@Preview
@Composable
private fun RangePickerNoPermissionPreview() {
    RangeStatsTheme {
        Box(modifier = Modifier.background(TacBgPanel)) {
            RangePickerContent(
                state = RangePickerUiModel(nearby = NearbyUiState.NoPermission(isPermanentlyDenied = false)),
                onAction = {},
            )
        }
    }
}
