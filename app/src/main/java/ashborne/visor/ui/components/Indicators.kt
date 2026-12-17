package ashborne.visor.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

enum class ChipStyle { Outlined, Filled }

@Composable
fun StatusChip(
    text: String,
    modifier: Modifier = Modifier,
    style: ChipStyle = ChipStyle.Outlined,
    @DrawableRes icon: Int? = null,
    dotOn: Boolean = true,
) {
    val filled = style == ChipStyle.Filled
    val frame = if (filled) {
        Modifier.background(VisorColors.Accent)
    } else {
        Modifier.border(1.dp, VisorColors.Border)
    }
    Row(
        modifier = modifier
            .then(frame)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            VisorIcon(icon = icon, tint = VisorColors.Accent, size = 16.dp)
        } else {
            val dot = when {
                filled -> VisorColors.OnAccent
                dotOn -> VisorColors.Accent
                else -> VisorColors.BorderStrong
            }
            Box(
                Modifier
                    .size(8.dp)
                    .background(dot),
            )
        }
        VisorText(
            text = text,
            style = if (filled) VisorType.CaptionStrong else VisorType.Caption,
            color = if (filled) VisorColors.OnAccent else VisorColors.TextTertiary,
        )
    }
}

@Composable
fun SwitchTrack(checked: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 52.dp, height = 30.dp)
            .background(if (checked) VisorColors.Accent else VisorColors.BorderStrong)
            .padding(horizontal = 3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .size(24.dp)
                .background(if (checked) VisorColors.OnAccent else VisorColors.TextTertiary),
        )
    }
}

@Composable
fun VoiceLevelBars(levels: List<Float>, description: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        levels.forEach { level ->
            Box(
                Modifier
                    .width(8.dp)
                    .height(96.dp * level.coerceIn(0f, 1f))
                    .background(if (level < QUIET_LEVEL) VisorColors.BorderStrong else VisorColors.Accent),
            )
        }
    }
}

private const val QUIET_LEVEL = 0.3f
