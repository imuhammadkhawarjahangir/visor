package ashborne.visor.ui.screens.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.Eyebrow
import ashborne.visor.ui.components.Panel
import ashborne.visor.ui.components.PrimaryButton
import ashborne.visor.ui.components.Rule
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.SecondaryButton
import ashborne.visor.ui.components.StatusChip
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.components.VisorText
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.screens.ConfirmRequest
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun ConfirmScreen(
    request: ConfirmRequest,
    onSend: () -> Unit,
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
            StatusChip(text = stringResource(R.string.confirm_chip), icon = R.drawable.ic_speaker)
        }
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Eyebrow(text = stringResource(R.string.confirm_eyebrow))
                ScreenTitle(text = stringResource(R.string.confirm_title), style = VisorType.Display)
            }
            Panel(
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(VisorColors.Border),
                        contentAlignment = Alignment.Center,
                    ) {
                        VisorText(text = request.contactName.take(1).uppercase(), style = VisorType.Avatar)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        VisorText(text = request.contactName, style = VisorType.ContactName)
                        VisorText(text = request.channel, style = VisorType.Caption, color = VisorColors.TextSecondary)
                    }
                }
                Rule()
                VisorText(text = request.message, style = VisorType.Spoken)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton(
                text = stringResource(R.string.confirm_send),
                onClick = onSend,
                height = 88.dp,
                textStyle = VisorType.ButtonHuge,
                hint = stringResource(R.string.confirm_send_hint),
            )
            SecondaryButton(
                text = stringResource(R.string.confirm_cancel),
                onClick = onCancel,
                hint = stringResource(R.string.confirm_cancel_hint),
            )
            VisorText(
                text = stringResource(R.string.confirm_footer),
                style = VisorType.Hint,
                modifier = Modifier.fillMaxWidth(),
                color = VisorColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@VisorPreview
@Composable
private fun ConfirmScreenPreview() {
    ConfirmScreen(request = FakeData.demoRequest, onSend = {}, onCancel = {})
}
