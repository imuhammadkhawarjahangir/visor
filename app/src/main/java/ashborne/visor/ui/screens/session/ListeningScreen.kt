package ashborne.visor.ui.screens.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.ChipStyle
import ashborne.visor.ui.components.Eyebrow
import ashborne.visor.ui.components.Panel
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.SecondaryButton
import ashborne.visor.ui.components.StatusChip
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.components.VisorText
import ashborne.visor.ui.components.VoiceLevelBars
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun ListeningScreen(
    transcript: String,
    levels: List<Float>,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        SessionHeader {
            StatusChip(text = stringResource(R.string.listening_chip), style = ChipStyle.Filled)
        }
        Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Eyebrow(text = stringResource(R.string.listening_eyebrow))
                ScreenTitle(text = stringResource(R.string.listening_title), style = VisorType.Display)
            }
            VoiceLevelBars(levels = levels, description = stringResource(R.string.listening_levels))
            Panel(
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VisorText(
                    text = stringResource(R.string.listening_heard_so_far),
                    style = VisorType.Caption,
                    color = VisorColors.TextSecondary,
                )
                VisorText(text = transcript, style = VisorType.Spoken)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton(text = stringResource(R.string.listening_cancel), onClick = onCancel)
            VisorText(
                text = stringResource(R.string.listening_cancel_hint),
                style = VisorType.Hint,
                modifier = Modifier.fillMaxWidth(),
                color = VisorColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun SessionHeader(chip: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VisorText(text = stringResource(R.string.assistant_name), style = VisorType.Brand)
        chip()
    }
}

@VisorPreview
@Composable
private fun ListeningScreenPreview() {
    ListeningScreen(transcript = FakeData.DEMO_TRANSCRIPT, levels = FakeData.voiceLevels, onCancel = {})
}
