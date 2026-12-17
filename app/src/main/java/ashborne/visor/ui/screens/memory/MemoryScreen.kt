package ashborne.visor.ui.screens.memory

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.BackLink
import ashborne.visor.ui.components.OutlineButton
import ashborne.visor.ui.components.Rule
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.SettingsGroup
import ashborne.visor.ui.components.VisorIcon
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.components.VisorText
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.screens.MemoryEntry
import ashborne.visor.ui.screens.MemoryGroup
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun MemoryScreen(
    entries: List<MemoryEntry>,
    onBack: () -> Unit,
    onForget: (MemoryEntry) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BackLink(text = stringResource(R.string.memory_back), onClick = onBack)
                ScreenTitle(text = stringResource(R.string.memory_title))
                VisorText(
                    text = stringResource(R.string.memory_body),
                    style = VisorType.Body,
                    color = VisorColors.TextSecondary,
                )
            }
            if (entries.isEmpty()) {
                VisorText(
                    text = stringResource(R.string.memory_empty),
                    style = VisorType.Body,
                    color = VisorColors.TextSecondary,
                )
            }
            MemorySection(R.string.memory_group_people, entries.filter { it.group == MemoryGroup.People }, onForget)
            MemorySection(R.string.memory_group_defaults, entries.filter { it.group == MemoryGroup.Defaults }, onForget)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            VisorText(
                text = stringResource(R.string.memory_hint),
                style = VisorType.Hint,
                modifier = Modifier.fillMaxWidth(),
                color = VisorColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
            OutlineButton(text = stringResource(R.string.memory_add), onClick = onAdd, color = VisorColors.Accent)
        }
    }
}

@Composable
private fun MemorySection(@StringRes title: Int, entries: List<MemoryEntry>, onForget: (MemoryEntry) -> Unit) {
    if (entries.isEmpty()) return
    SettingsGroup(title = stringResource(title)) {
        entries.forEachIndexed { index, entry ->
            if (index > 0) Rule()
            MemoryRow(entry = entry, onForget = { onForget(entry) })
        }
    }
}

@Composable
private fun MemoryRow(entry: MemoryEntry, onForget: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            VisorText(text = stringResource(R.string.quoted, entry.phrase), style = VisorType.RowTitle)
            VisorText(text = entry.meaning, style = VisorType.Caption, color = VisorColors.TextSecondary)
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(role = Role.Button, onClick = onForget),
            contentAlignment = Alignment.Center,
        ) {
            VisorIcon(
                icon = R.drawable.ic_close,
                tint = VisorColors.TextSecondary,
                size = 18.dp,
                contentDescription = stringResource(R.string.memory_forget, entry.phrase),
            )
        }
    }
}

@VisorPreview
@Composable
private fun MemoryScreenPreview() {
    MemoryScreen(entries = FakeData.memories, onBack = {}, onForget = {}, onAdd = {})
}
