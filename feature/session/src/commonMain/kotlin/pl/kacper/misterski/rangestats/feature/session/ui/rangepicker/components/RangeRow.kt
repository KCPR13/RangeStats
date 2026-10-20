package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgCard
import pl.kacper.misterski.rangestats.core.ui.theme.TacBorder
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextPrimary
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerUiModel.RangeRowUiModel

@Composable
internal fun RangeRow(
    range: RangeRowUiModel,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(TacBgCard, RoundedCornerShape(Dimen.dp8))
                .border(Dimen.dp1, TacBorder, RoundedCornerShape(Dimen.dp8))
                .clickable(onClick = onClick)
                .padding(horizontal = Dimen.dp14, vertical = Dimen.dp12),
        horizontalArrangement = Arrangement.spacedBy(Dimen.dp12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = range.name,
            color = TacTextPrimary,
            fontSize = FontSize.sp13,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        range.distance?.let { distance ->
            Text(
                text = stringResource(distance.formatRes, distance.value),
                color = TacTextMuted,
                fontSize = FontSize.sp11,
            )
        }
    }
}

@Preview
@Composable
private fun RangeRowPreview() {
    RangeStatsTheme {
        RangeRow(range = RangeRowUiModel("node/1", "Strzelnica LOK Łódź", null), onClick = {})
    }
}
