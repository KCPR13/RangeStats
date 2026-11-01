package pl.kacper.misterski.rangestats.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import pl.kacper.misterski.rangestats.core.ui.theme.Dimen
import pl.kacper.misterski.rangestats.core.ui.theme.FontSize
import pl.kacper.misterski.rangestats.core.ui.theme.LetterSpacing
import pl.kacper.misterski.rangestats.core.ui.theme.RangeStatsTheme
import pl.kacper.misterski.rangestats.core.ui.theme.TacAccent
import pl.kacper.misterski.rangestats.core.ui.theme.TacBgPanel

@Composable
fun TacTopBar(
    title: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(TacBgPanel)
                .windowInsetsPadding(
                    WindowInsets.safeContent.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ).padding(vertical = Dimen.dp12),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = title,
            color = TacAccent,
            fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
            fontSize = FontSize.sp18,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = LetterSpacing.em10,
        )
    }
}

@Preview
@Composable
private fun TacTopBarPreview() {
    RangeStatsTheme {
        TacTopBar(title = "HISTORIA")
    }
}
