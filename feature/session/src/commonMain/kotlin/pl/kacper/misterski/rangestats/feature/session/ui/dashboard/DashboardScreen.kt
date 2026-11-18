package pl.kacper.misterski.rangestats.feature.session.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.domain.enums.TargetType
import pl.kacper.misterski.rangestats.core.domain.models.Session
import pl.kacper.misterski.rangestats.core.navigation.BottomNavDestination
import pl.kacper.misterski.rangestats.core.ui.component.TacScaffold
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.LetterSpacing
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgCard
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgElevated
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgPanel
import pl.kacper.misterski.rangestats.core.ui.theme.TacBorder
import pl.kacper.misterski.rangestats.core.ui.theme.TacGreen
import pl.kacper.misterski.rangestats.core.ui.theme.TacRed
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextPrimary
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextSecondary
import rangestats.feature.session.generated.resources.Res
import rangestats.feature.session.generated.resources.common_percent_format
import rangestats.feature.session.generated.resources.dashboard_app_logo
import rangestats.feature.session.generated.resources.dashboard_distance_m_format
import rangestats.feature.session.generated.resources.dashboard_empty_dash
import rangestats.feature.session.generated.resources.dashboard_greeting
import rangestats.feature.session.generated.resources.dashboard_greeting_fallback_name
import rangestats.feature.session.generated.resources.dashboard_history_link
import rangestats.feature.session.generated.resources.dashboard_last_session
import rangestats.feature.session.generated.resources.dashboard_no_sessions
import rangestats.feature.session.generated.resources.dashboard_progress_label
import rangestats.feature.session.generated.resources.dashboard_score_label
import rangestats.feature.session.generated.resources.dashboard_stat_avg_score
import rangestats.feature.session.generated.resources.dashboard_stat_best
import rangestats.feature.session.generated.resources.dashboard_stat_sessions
import rangestats.feature.session.generated.resources.dashboard_stat_shots
import rangestats.feature.session.generated.resources.dashboard_title
import rangestats.feature.session.generated.resources.dashboard_total_suffix

@Composable
fun DashboardScreen(
    state: DashboardUiModel,
    onAction: (DashboardAction) -> Unit,
    onBottomNavigate: (BottomNavDestination) -> Unit,
) {
    LaunchedEffect(Unit) {
        onAction(DashboardAction.OnStart)
    }

    TacScaffold(
        selectedNav = BottomNavDestination.Home,
        onBottomNavigate = onBottomNavigate,
        topBar = { DashboardHeader(displayName = state.displayName) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(top = Dimen.dp16),
            verticalArrangement = Arrangement.spacedBy(Dimen.dp14),
        ) {
            StatsGrid(state = state)
            ProgressSection()
            LastSessionSection(
                session = state.lastSession,
                onHistoryClick = { onAction(DashboardAction.OpenHistory) },
            )
        }
    }
}

@Composable
private fun DashboardHeader(displayName: String) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(TacBgPanel)
                .windowInsetsPadding(
                    WindowInsets.safeContent.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ).padding(vertical = Dimen.dp12),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = stringResource(Res.string.dashboard_title),
                color = TacAccent,
                fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
                fontSize = FontSize.sp18,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = LetterSpacing.em10,
            )
            Text(
                text =
                    stringResource(
                        Res.string.dashboard_greeting,
                        displayName.ifEmpty { stringResource(Res.string.dashboard_greeting_fallback_name) },
                    ),
                color = TacTextMuted,
                fontSize = FontSize.sp13,
            )
        }
        Box(
            modifier =
                Modifier
                    .size(Dimen.dp38)
                    .background(TacBgElevated, RoundedCornerShape(Dimen.dp4))
                    .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp4)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.dashboard_app_logo),
                color = TacAccent,
                fontSize = FontSize.sp13,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun StatsGrid(state: DashboardUiModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimen.dp8),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimen.dp8),
        ) {
            StatCard(
                label = stringResource(Res.string.dashboard_stat_sessions),
                value = state.totalSessions.toString(),
                valueSuffix = stringResource(Res.string.dashboard_total_suffix),
                delta = null,
            )
            StatCard(
                label = stringResource(Res.string.dashboard_stat_shots),
                value = state.shotsLabel,
                valueSuffix = null,
                delta = null,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimen.dp8),
        ) {
            StatCard(
                label = stringResource(Res.string.dashboard_stat_avg_score),
                value = state.avgScoreLabel,
                valueSuffix = null,
                delta = null,
            )
            StatCard(
                label = stringResource(Res.string.dashboard_stat_best),
                value = state.bestScoreLabel,
                valueSuffix = null,
                delta = null,
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    valueSuffix: String?,
    delta: DashboardUiModel.StatDeltaUiModel?,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(TacBgCard, RoundedCornerShape(Dimen.dp8))
                .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp8))
                .padding(horizontal = Dimen.dp14, vertical = Dimen.dp12),
    ) {
        Text(
            text = label,
            color = TacTextMuted,
            fontSize = FontSize.sp10,
            letterSpacing = LetterSpacing.em10,
        )
        Spacer(Modifier.height(Dimen.dp4))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                color = TacTextPrimary,
                fontSize = FontSize.sp24,
                fontWeight = FontWeight.SemiBold,
                lineHeight = FontSize.sp24,
            )
            if (valueSuffix != null) {
                Text(
                    text = valueSuffix,
                    color = TacTextMuted,
                    fontSize = FontSize.sp13,
                    modifier = Modifier.padding(start = Dimen.dp4, bottom = Dimen.dp4),
                )
            }
        }
        if (delta != null) {
            Text(
                text = delta.text,
                color = if (delta.isPositive) TacGreen else TacRed,
                fontSize = FontSize.sp11,
            )
        }
    }
}

@Composable
private fun ProgressSection() {
    Column {
        Text(
            text = stringResource(Res.string.dashboard_progress_label),
            color = TacTextMuted,
            fontSize = FontSize.sp10,
            letterSpacing = LetterSpacing.em12,
        )
        Spacer(Modifier.height(Dimen.dp8))
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(Dimen.dp100)
                    .background(TacBgCard, RoundedCornerShape(Dimen.dp8))
                    .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp8)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.dashboard_empty_dash),
                color = TacTextMuted,
                fontSize = FontSize.sp12,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LastSessionSection(
    session: Session?,
    onHistoryClick: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.dashboard_last_session),
                color = TacTextMuted,
                fontSize = FontSize.sp10,
                letterSpacing = LetterSpacing.em12,
            )
            Text(
                text = stringResource(Res.string.dashboard_history_link),
                color = TacAccent,
                fontSize = FontSize.sp10,
                modifier = Modifier.clickable(onClick = onHistoryClick),
            )
        }
        Spacer(Modifier.height(Dimen.dp8))
        if (session != null) {
            LastSessionCard(session = session)
        } else {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(TacBgCard, RoundedCornerShape(Dimen.dp8))
                        .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp8))
                        .padding(Dimen.dp16),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.dashboard_no_sessions),
                    color = TacTextMuted,
                    fontSize = FontSize.sp12,
                )
            }
        }
    }
}

@Composable
private fun LastSessionCard(session: Session) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(TacBgCard, RoundedCornerShape(Dimen.dp8))
                .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp8))
                .padding(horizontal = Dimen.dp14, vertical = Dimen.dp12),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = session.locationName,
                color = TacTextSecondary,
                fontSize = FontSize.sp13,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = stringResource(Res.string.dashboard_distance_m_format, session.distanceMeters),
                color = TacTextMuted,
                fontSize = FontSize.sp11,
            )
        }
        val score = session.score
        if (score != null) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(Res.string.common_percent_format, score.toInt()),
                    color = TacAccent,
                    fontSize = FontSize.sp20,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = FontSize.sp20,
                )
                Text(
                    text = stringResource(Res.string.dashboard_score_label),
                    color = TacTextMuted,
                    fontSize = FontSize.sp10,
                )
            }
        }
    }
}

@Preview
@Composable
private fun DashboardScreenPreview() {
    RangeStatsTheme {
        DashboardScreen(
            state =
                DashboardUiModel(
                    totalSessions = 24,
                    avgScoreLabel = "87%",
                    shotsLabel = "1.2k",
                    bestScoreLabel = "98%",
                    lastSession =
                        Session(
                            id = 1L,
                            weaponName = "w1",
                            locationName = "Strzelnica Łódź",
                            distanceMeters = 25,
                            targetType = TargetType.ISSF_ROUND,
                            shots = emptyList(),
                            startedAt = 0L,
                            finishedAt = null,
                            score = 91f,
                        ),
                ),
            onAction = {},
            onBottomNavigate = {},
        )
    }
}
