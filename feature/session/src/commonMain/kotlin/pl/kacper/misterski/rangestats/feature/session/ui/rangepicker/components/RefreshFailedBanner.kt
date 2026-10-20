package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacRed
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextSecondary
import rangestats.feature.session.generated.resources.Res
import rangestats.feature.session.generated.resources.range_picker_refresh_failed
import rangestats.feature.session.generated.resources.range_picker_retry

@Composable
internal fun RefreshFailedBanner(onRetry: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .border(Dimen.dp1, TacRed, RoundedCornerShape(Dimen.dp8))
                .padding(horizontal = Dimen.dp14, vertical = Dimen.dp8),
        horizontalArrangement = Arrangement.spacedBy(Dimen.dp12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.range_picker_refresh_failed),
            color = TacTextSecondary,
            fontSize = FontSize.sp12,
            modifier = Modifier.weight(1f),
        )
        LinkText(text = stringResource(Res.string.range_picker_retry), onClick = onRetry)
    }
}

@Preview
@Composable
private fun RefreshFailedBannerPreview() {
    RangeStatsTheme {
        RefreshFailedBanner(onRetry = {})
    }
}
