package ashborne.visor.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

enum class VisorTab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    Home(R.string.nav_home, R.drawable.ic_nav_home),
    Activity(R.string.nav_activity, R.drawable.ic_nav_activity),
    Settings(R.string.nav_settings, R.drawable.ic_nav_settings),
}

@Composable
fun BottomNavBar(selected: VisorTab, onSelect: (VisorTab) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Rule()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .selectableGroup(),
        ) {
            VisorTab.entries.forEach { tab ->
                val color = if (tab == selected) VisorColors.Accent else VisorColors.TextPrimary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .selectable(selected = tab == selected, role = Role.Tab, onClick = { onSelect(tab) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    VisorIcon(icon = tab.icon, tint = color, size = 22.dp)
                    VisorText(text = stringResource(tab.label), style = VisorType.NavLabel, color = color)
                }
            }
        }
    }
}

@Composable
fun BackLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VisorIcon(icon = R.drawable.ic_back, tint = VisorColors.TextPrimary, size = 18.dp)
        VisorText(text = text, style = VisorType.ButtonSmall)
    }
}
