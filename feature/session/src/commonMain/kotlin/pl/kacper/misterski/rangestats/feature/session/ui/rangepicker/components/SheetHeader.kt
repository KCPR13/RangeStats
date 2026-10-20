package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import pl.kacper.misterski.rangestats.core.ui.core_x
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.LetterSpacing
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgElevated
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted
import rangestats.feature.session.generated.resources.Res
import rangestats.feature.session.generated.resources.range_picker_title

@Composable
internal fun SheetHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.range_picker_title),
            color = TacAccent,
            fontSize = FontSize.sp11,
            fontWeight = FontWeight.Medium,
            letterSpacing = LetterSpacing.em12,
        )
        Box(
            modifier =
                Modifier
                    .size(Dimen.dp24)
                    .background(TacBgElevated, RoundedCornerShape(Dimen.dp4))
                    .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(pl.kacper.misterski.rangestats.core.ui.Res.string.core_x),
                color = TacTextMuted,
                fontSize = FontSize.sp12,
            )
        }
    }
}

@Preview
@Composable
private fun SheetHeaderPreview() {
    RangeStatsTheme {
        SheetHeader(onClose = {})
    }
}
