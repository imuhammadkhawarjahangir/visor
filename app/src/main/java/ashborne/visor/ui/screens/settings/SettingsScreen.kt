package ashborne.visor.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.OutlineButton
import ashborne.visor.ui.components.Rule
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.SettingsGroup
import ashborne.visor.ui.components.SwitchRow
import ashborne.visor.ui.components.ValueRow
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.screens.AskBefore
import ashborne.visor.ui.screens.SettingsUiState
import ashborne.visor.ui.theme.VisorColors

@Composable
fun ColumnScope.SettingsContent(
    state: SettingsUiState,
    memoryCount: Int,
    onAskBeforeChange: (AskBefore, Boolean) -> Unit,
    onUnlockForTasksChange: (Boolean) -> Unit,
    onOpenMemory: () -> Unit,
    onStopFriday: () -> Unit,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenTitle(text = stringResource(R.string.settings_title))
            SettingsGroup(title = stringResource(R.string.settings_group_voice)) {
                ValueRow(
                    label = stringResource(R.string.settings_wake_word),
                    value = state.wakePhrase,
                    highlightValue = true,
                )
                Rule()
                ValueRow(
                    label = stringResource(R.string.settings_talks_back),
                    value = stringResource(R.string.settings_talks_back_headset),
                )
            }
            SettingsGroup(title = stringResource(R.string.settings_group_ask_before)) {
                AskBeforeRow(R.string.settings_ask_messages, AskBefore.Messages, state, onAskBeforeChange)
                Rule()
                AskBeforeRow(R.string.settings_ask_calls, AskBefore.Calls, state, onAskBeforeChange)
                Rule()
                AskBeforeRow(R.string.settings_ask_music_and_maps, AskBefore.MusicAndMaps, state, onAskBeforeChange)
            }
            SettingsGroup(title = stringResource(R.string.settings_group_lock_screen)) {
                ValueRow(
                    label = stringResource(R.string.settings_trusted_headphones),
                    value = state.trustedHeadphones ?: stringResource(R.string.settings_not_chosen),
                )
                Rule()
                SwitchRow(
                    label = stringResource(R.string.settings_unlock_for_tasks),
                    checked = state.unlockForTasks,
                    onCheckedChange = onUnlockForTasksChange,
                )
                Rule()
                ValueRow(
                    label = stringResource(R.string.settings_phone_pin),
                    value = stringResource(if (state.pinSet) R.string.settings_pin_set else R.string.settings_pin_not_set),
                )
            }
            SettingsGroup(title = stringResource(R.string.settings_group_brain)) {
                ValueRow(label = stringResource(R.string.settings_ai_model), value = state.modelName)
                Rule()
                ValueRow(
                    label = stringResource(R.string.settings_api_key),
                    value = stringResource(
                        if (state.apiKeySaved) R.string.settings_api_key_saved else R.string.settings_api_key_missing,
                    ),
                )
                Rule()
                ValueRow(
                    label = stringResource(R.string.settings_memory),
                    value = pluralStringResource(R.plurals.settings_memory_count, memoryCount, memoryCount),
                    onClick = onOpenMemory,
                )
            }
        }
        OutlineButton(
            text = stringResource(R.string.settings_stop),
            onClick = onStopFriday,
            color = VisorColors.Danger,
            height = 52.dp,
        )
    }
}

@Composable
private fun AskBeforeRow(
    label: Int,
    item: AskBefore,
    state: SettingsUiState,
    onChange: (AskBefore, Boolean) -> Unit,
) {
    SwitchRow(
        label = stringResource(label),
        checked = item in state.askBefore,
        onCheckedChange = { onChange(item, it) },
    )
}

@VisorPreview
@Composable
private fun SettingsPreview() {
    Column(Modifier.fillMaxSize()) {
        SettingsContent(
            state = FakeData.settings,
            memoryCount = FakeData.memories.size,
            onAskBeforeChange = { _, _ -> },
            onUnlockForTasksChange = {},
            onOpenMemory = {},
            onStopFriday = {},
        )
    }
}
