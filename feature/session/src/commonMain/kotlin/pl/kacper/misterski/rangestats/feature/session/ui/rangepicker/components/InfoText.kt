package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacTextSecondary

@Composable
internal fun InfoText(text: String) {
    Text(text = text, color = TacTextSecondary, fontSize = FontSize.sp13)
}

@Preview
@Composable
private fun InfoTextPreview() {
    RangeStatsTheme {
        InfoText(text = "Brak strzelnic w promieniu 50 km")
    }
}
