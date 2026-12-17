package ashborne.visor.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    textStyle: TextStyle = VisorType.ButtonLarge,
    hint: String? = null,
    enabled: Boolean = true,
) {
    val content = if (enabled) VisorColors.OnAccent else VisorColors.TextSecondary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(if (enabled) VisorColors.Accent else VisorColors.Border)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        VisorText(text = text, style = textStyle, color = content)
        if (hint != null) {
            VisorText(text = hint, style = VisorType.HintStrong, color = content)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
    borderColor: Color = VisorColors.BorderStrong,
    textStyle: TextStyle = VisorType.ButtonTall,
    hint: String? = null,
    @DrawableRes icon: Int? = null,
) {
    val base = modifier
        .fillMaxWidth()
        .height(height)
        .background(VisorColors.Surface)
        .border(1.dp, borderColor)
        .clickable(role = Role.Button, onClick = onClick)
    if (icon != null) {
        Row(
            modifier = base,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VisorIcon(icon = icon, tint = VisorColors.TextPrimary, size = 20.dp)
            VisorText(text = text, style = textStyle)
        }
    } else {
        Column(
            modifier = base,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            VisorText(text = text, style = textStyle)
            if (hint != null) {
                VisorText(text = hint, style = VisorType.Hint, color = VisorColors.TextSecondary)
            }
        }
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .border(1.dp, color)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VisorText(text = text, style = VisorType.ButtonRow, color = color)
    }
}

@Composable
fun CompactButton(
    text: String,
    onClick: () -> Unit,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = if (highlighted) {
        Modifier.background(VisorColors.Accent)
    } else {
        Modifier.border(1.dp, VisorColors.BorderStrong)
    }
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 84.dp)
            .height(44.dp)
            .then(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VisorText(
            text = text,
            style = VisorType.ButtonSmall,
            color = if (highlighted) VisorColors.OnAccent else VisorColors.TextPrimary,
        )
    }
}
