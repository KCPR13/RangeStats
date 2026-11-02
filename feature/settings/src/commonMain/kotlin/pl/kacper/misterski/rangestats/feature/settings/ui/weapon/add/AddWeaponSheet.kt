package pl.kacper.misterski.rangestats.feature.settings.ui.weapon.add

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.domain.enums.WeaponType
import pl.kacper.misterski.rangestats.core.ui.component.TacButton
import pl.kacper.misterski.rangestats.core.ui.component.TacChip
import pl.kacper.misterski.rangestats.core.ui.component.TacTextField
import pl.kacper.misterski.rangestats.core.ui.core_x
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgDeep
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgElevated
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgPanel
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted
import rangestats.feature.settings.generated.resources.Res
import rangestats.feature.settings.generated.resources.add_weapon_name_label
import rangestats.feature.settings.generated.resources.add_weapon_name_placeholder
import rangestats.feature.settings.generated.resources.add_weapon_save
import rangestats.feature.settings.generated.resources.add_weapon_title
import rangestats.feature.settings.generated.resources.add_weapon_type_label
import rangestats.feature.settings.generated.resources.weapon_badge_pistol
import rangestats.feature.settings.generated.resources.weapon_badge_revolver
import rangestats.feature.settings.generated.resources.weapon_badge_rifle
import rangestats.feature.settings.generated.resources.weapon_badge_shotgun

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWeaponSheet(
    state: AddWeaponUiModel,
    onAction: (AddWeaponAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        onAction(AddWeaponAction.OnStart)
    }

    ModalBottomSheet(
        onDismissRequest = { onAction(AddWeaponAction.Dismiss) },
        sheetState = sheetState,
        containerColor = TacBgPanel,
        modifier = modifier,
    ) {
        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current

        LaunchedEffect(sheetState) {
            snapshotFlow { sheetState.targetValue }
                .filter { it == SheetValue.Expanded }
                .collect {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
        }

        AddWeaponSheetContent(
            state = state,
            onAction = onAction,
            focusRequester = focusRequester,
            onNameDone = {
                focusManager.clearFocus()
                keyboardController?.hide()
            },
        )
    }
}

@Composable
private fun AddWeaponSheetContent(
    state: AddWeaponUiModel,
    onAction: (AddWeaponAction) -> Unit,
    focusRequester: FocusRequester,
    onNameDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = Dimen.dp20, vertical = Dimen.dp16),
        verticalArrangement = Arrangement.spacedBy(Dimen.dp16),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.add_weapon_title),
                color = TacAccent,
                fontSize = FontSize.sp11,
                fontWeight = FontWeight.Medium,
            )
            Box(
                modifier =
                    Modifier
                        .size(Dimen.dp24)
                        .background(TacBgElevated, RoundedCornerShape(Dimen.dp4))
                        .clickable(onClick = { onAction(AddWeaponAction.Dismiss) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(pl.kacper.misterski.rangestats.core.ui.Res.string.core_x),
                    color = TacTextMuted,
                    fontSize = FontSize.sp12,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimen.dp7)) {
            FieldLabel(text = stringResource(Res.string.add_weapon_name_label))
            TacTextField(
                value = state.name,
                onValueChange = { onAction(AddWeaponAction.NameChanged(it)) },
                modifier = Modifier.focusRequester(focusRequester),
                placeholder = stringResource(Res.string.add_weapon_name_placeholder),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onNameDone() }),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimen.dp7)) {
            FieldLabel(text = stringResource(Res.string.add_weapon_type_label))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimen.dp7)) {
                items(state.weaponTypeOptions) { option ->
                    TacChip(
                        label = stringResource(option.labelRes),
                        selected = option.selected,
                        onClick = { onAction(AddWeaponAction.TypeSelected(option.type)) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Dimen.dp7)) {
            FieldLabel(text = stringResource(state.ammoLabelRes))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimen.dp7)) {
                items(state.ammoOptions) { option ->
                    TacChip(
                        label = option.label,
                        selected = option.selected,
                        onClick = { onAction(AddWeaponAction.AmmoSelected(option)) },
                    )
                }
            }
        }

        TacButton(
            text = stringResource(Res.string.add_weapon_save),
            onClick = { onAction(AddWeaponAction.Save) },
            enabled = state.name.isNotBlank() && !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(Dimen.dp16))
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = TacTextMuted,
        fontSize = FontSize.sp9,
    )
}

@Preview
@Composable
private fun AddWeaponSheetContentPreview() {
    RangeStatsTheme {
        Box(modifier = Modifier.fillMaxSize().background(TacBgDeep)) {
            AddWeaponSheetContent(
                state =
                    AddWeaponUiModel(
                        name = "Glock 19",
                        selectedType = WeaponType.PISTOL,
                        weaponTypeOptions =
                            listOf(
                                AddWeaponUiModel.WeaponTypeOptionUiModel(
                                    WeaponType.PISTOL,
                                    Res.string.weapon_badge_pistol,
                                    selected = true,
                                ),
                                AddWeaponUiModel.WeaponTypeOptionUiModel(
                                    WeaponType.REVOLVER,
                                    Res.string.weapon_badge_revolver,
                                ),
                                AddWeaponUiModel.WeaponTypeOptionUiModel(
                                    WeaponType.SHOTGUN,
                                    Res.string.weapon_badge_shotgun,
                                ),
                                AddWeaponUiModel.WeaponTypeOptionUiModel(
                                    WeaponType.RIFLE,
                                    Res.string.weapon_badge_rifle,
                                ),
                            ),
                    ),
                onAction = {},
                focusRequester = remember { FocusRequester() },
                onNameDone = {},
                modifier = Modifier.fillMaxWidth().background(TacBgPanel),
            )
        }
    }
}
