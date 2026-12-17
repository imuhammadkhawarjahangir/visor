package ashborne.visor.ui.screens.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.CompactButton
import ashborne.visor.ui.components.Eyebrow
import ashborne.visor.ui.components.Panel
import ashborne.visor.ui.components.PrimaryButton
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.VisorIcon
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.components.VisorText
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun SetupScreen(
    state: SetupUiState,
    onItemAction: (SetupItem) -> Unit,
    onStartListening: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Eyebrow(text = stringResource(R.string.setup_eyebrow))
            ScreenTitle(text = stringResource(R.string.setup_title))
            VisorText(
                text = stringResource(R.string.setup_body),
                style = VisorType.Body,
                color = VisorColors.TextSecondary,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            state.items.forEach { item ->
                SetupRow(
                    item = item,
                    done = item in state.done,
                    isNext = item == state.next,
                    onAction = { onItemAction(item) },
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SetupProgress(state)
            PrimaryButton(
                text = stringResource(R.string.setup_start_listening),
                onClick = onStartListening,
                enabled = state.canStart,
            )
        }
    }
}

@Composable
private fun SetupRow(item: SetupItem, done: Boolean, isNext: Boolean, onAction: () -> Unit) {
    Panel(borderColor = if (isNext) VisorColors.Accent else VisorColors.Border) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                VisorText(text = stringResource(item.title), style = VisorType.RowTitle)
                VisorText(
                    text = stringResource(item.detail),
                    style = VisorType.Caption,
                    color = VisorColors.TextSecondary,
                )
            }
            if (done) {
                Row(
                    modifier = Modifier.heightIn(min = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VisorIcon(icon = R.drawable.ic_check, tint = VisorColors.TextTertiary, size = 18.dp)
                    VisorText(
                        text = stringResource(item.doneLabel),
                        style = VisorType.Status,
                        color = VisorColors.TextTertiary,
                    )
                }
            } else {
                CompactButton(text = stringResource(item.action), onClick = onAction, highlighted = isNext)
            }
        }
    }
}

@Composable
private fun SetupProgress(state: SetupUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            VisorText(
                text = stringResource(R.string.setup_progress, state.doneCount, state.total),
                style = VisorType.Caption,
                color = VisorColors.TextSecondary,
            )
            val next = state.next
            VisorText(
                text = if (next != null) {
                    stringResource(R.string.setup_next, stringResource(next.title))
                } else {
                    stringResource(R.string.setup_all_done)
                },
                style = VisorType.Caption,
                color = VisorColors.TextSecondary,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(VisorColors.Border),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(state.doneCount.toFloat() / state.total)
                    .fillMaxHeight()
                    .background(VisorColors.Accent),
            )
        }
    }
}

@VisorPreview
@Composable
private fun SetupScreenPreview() {
    SetupScreen(state = FakeData.setup, onItemAction = {}, onStartListening = {})
}

@VisorPreview
@Composable
private fun SetupScreenReadyPreview() {
    SetupScreen(state = SetupUiState(done = SetupItem.entries.toSet()), onItemAction = {}, onStartListening = {})
}
