package ashborne.visor.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun VisorText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = VisorColors.TextPrimary,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    BasicText(text = text, modifier = modifier, style = style.copy(color = color, textAlign = textAlign))
}

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = VisorColors.Accent) {
    VisorText(text = text.uppercase(), style = VisorType.Eyebrow, modifier = modifier, color = color)
}

@Composable
fun ScreenTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = VisorType.Title,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    VisorText(
        text = text,
        style = style,
        modifier = modifier.semantics { heading() },
        textAlign = textAlign,
    )
}
