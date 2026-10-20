package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent

@Composable
internal fun LinkText(
    text: String,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        color = TacAccent,
        fontSize = FontSize.sp13,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Preview
@Composable
private fun LinkTextPreview() {
    RangeStatsTheme {
        LinkText(text = "Dodaj ręcznie", onClick = {})
    }
}
