package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.LetterSpacing
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextMuted

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = TacTextMuted,
        fontSize = FontSize.sp10,
        letterSpacing = LetterSpacing.em12,
    )
}

@Preview
@Composable
private fun SectionLabelPreview() {
    RangeStatsTheme {
        SectionLabel(text = "Ostatnio używane")
    }
}
