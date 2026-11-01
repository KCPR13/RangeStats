package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.ui.component.AnimatedLoader
import pl.kacper.misterski.rangestats.core.ui.component.TacScaffold
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.LetterSpacing
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgCard
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgDeep
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgPanel
import pl.kacper.misterski.rangestats.core.ui.theme.TacBorder
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextSecondary
import rangestats.feature.settings.generated.resources.Res
import rangestats.feature.settings.generated.resources.common_nav_back
import rangestats.feature.settings.generated.resources.licenses_title

@Composable
fun LicensesScreen(
    state: LicensesUiModel,
    onAction: (LicensesAction) -> Unit,
) {
    LaunchedEffect(Unit) {
        onAction(LicensesAction.OnStart)
    }

    TacScaffold(
        topBar = { LicensesHeader(onBack = { onAction(LicensesAction.Back) }) },
    ) { padding ->
        AnimatedLoader(
            isLoading = state.isLoading,
            modifier = Modifier.padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding()),
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = Dimen.dp16),
                modifier =
                    Modifier.fillMaxSize().background(TacBgDeep).padding(top = Dimen.dp16),
                verticalArrangement = Arrangement.spacedBy(Dimen.dp16),
            ) {
                itemsIndexed(state.libraries) { index, library ->
                    LibraryRow(
                        library = library,
                        onClick = { onAction(LicensesAction.ToggleExpand(index)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LicensesHeader(onBack: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(TacBgPanel)
                .windowInsetsPadding(
                    WindowInsets.safeContent.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ).padding(vertical = Dimen.dp12),
        horizontalArrangement = Arrangement.spacedBy(Dimen.dp12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(Dimen.dp32)
                    .background(TacBgCard, RoundedCornerShape(Dimen.dp4))
                    .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp4))
                    .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(Res.string.common_nav_back), color = TacTextMuted, fontSize = FontSize.sp18)
        }
        Text(
            text = stringResource(Res.string.licenses_title),
            color = TacAccent,
            fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
            fontSize = FontSize.sp18,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = LetterSpacing.em10,
        )
    }
}

@Composable
private fun LibraryRow(
    library: LicensesUiModel.LibraryUiModel,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(TacBgCard, RoundedCornerShape(Dimen.dp8))
                .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp8))
                .clickable(onClick = onClick)
                .padding(Dimen.dp14),
        verticalArrangement = Arrangement.spacedBy(Dimen.dp8),
    ) {
        Column {
            Text(
                text = library.name,
                color = TacTextSecondary,
                fontSize = FontSize.sp13,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = library.licenses.joinToString(" / ") { it.name },
                color = TacTextMuted,
                fontSize = FontSize.sp10,
            )
        }
        if (library.isExpanded) {
            library.licenses.forEach { license ->
                if (license.content != null) {
                    if (library.licenses.size > 1) {
                        Text(text = license.name, color = TacTextSecondary, fontSize = FontSize.sp10)
                    }
                    Text(text = license.content, color = TacTextMuted, fontSize = FontSize.sp10)
                }
            }
        }
    }
}

@Preview
@Composable
private fun LicensesScreenPreview() {
    RangeStatsTheme {
        LicensesScreen(
            state =
                LicensesUiModel(
                    isLoading = false,
                    libraries =
                        listOf(
                            LicensesUiModel.LibraryUiModel(
                                name = "Kotlin Coroutines",
                                licenses =
                                    listOf(
                                        LicensesUiModel.LibraryUiModel.LicenseUiModel(
                                            name = "Apache-2.0",
                                            content = "Licensed under the Apache License, Version 2.0...",
                                        ),
                                    ),
                                isExpanded = true,
                            ),
                            LicensesUiModel.LibraryUiModel(
                                name = "Koin",
                                licenses =
                                    listOf(
                                        LicensesUiModel.LibraryUiModel.LicenseUiModel(
                                            name = "Apache-2.0",
                                            content = "Licensed under the Apache License, Version 2.0...",
                                        ),
                                        LicensesUiModel.LibraryUiModel.LicenseUiModel(
                                            name = "MIT",
                                            content = "Permission is hereby granted, free of charge...",
                                        ),
                                    ),
                                isExpanded = false,
                            ),
                            LicensesUiModel.LibraryUiModel(
                                name = "Compose Multiplatform",
                                licenses =
                                    listOf(
                                        LicensesUiModel.LibraryUiModel.LicenseUiModel(
                                            name = "Apache-2.0",
                                            content = null,
                                        ),
                                    ),
                                isExpanded = false,
                            ),
                        ),
                ),
            onAction = {},
        )
    }
}
