package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted
import rangestats.feature.session.generated.resources.Res
import rangestats.feature.session.generated.resources.range_picker_manual_add
import rangestats.feature.session.generated.resources.range_picker_manual_hint

@Composable
internal fun ManualAddRow(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(bottom = Dimen.dp16),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.range_picker_manual_hint),
            color = TacTextMuted,
            fontSize = FontSize.sp12,
        )
        LinkText(text = stringResource(Res.string.range_picker_manual_add), onClick = onClick)
    }
}

@Preview
@Composable
private fun ManualAddRowPreview() {
    RangeStatsTheme {
        ManualAddRow(onClick = {})
    }
}
