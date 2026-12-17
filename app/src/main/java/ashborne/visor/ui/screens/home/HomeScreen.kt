package ashborne.visor.ui.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.Eyebrow
import ashborne.visor.ui.components.PrimaryButton
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.SecondaryButton
import ashborne.visor.ui.components.StatusChip
import ashborne.visor.ui.components.VisorIcon
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.components.VisorText
import ashborne.visor.ui.screens.HomeStatus
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

private data class StatusCopy(
    @StringRes val eyebrow: Int,
    @StringRes val title: Int,
    @StringRes val body: Int,
    val tone: Color,
)

private fun HomeStatus.statusCopy(): StatusCopy = when (this) {
    HomeStatus.Standby -> StatusCopy(
        R.string.home_standby_eyebrow, R.string.home_standby_title, R.string.home_standby_body, VisorColors.Accent,
    )
    HomeStatus.Paused -> StatusCopy(
        R.string.home_paused_eyebrow, R.string.home_paused_title, R.string.home_paused_body, VisorColors.TextSecondary,
    )
    HomeStatus.Stopped -> StatusCopy(
        R.string.home_stopped_eyebrow, R.string.home_stopped_title, R.string.home_stopped_body, VisorColors.TextSecondary,
    )
    HomeStatus.Thinking -> StatusCopy(
        R.string.home_thinking_eyebrow, R.string.home_thinking_title, R.string.home_thinking_body, VisorColors.Accent,
    )
    HomeStatus.Error -> StatusCopy(
        R.string.home_error_eyebrow, R.string.home_error_title, R.string.home_error_body, VisorColors.Danger,
    )
    HomeStatus.NeedsUnlock -> StatusCopy(
        R.string.home_locked_eyebrow, R.string.home_locked_title, R.string.home_locked_body, VisorColors.TextSecondary,
    )
}

@Composable
fun ColumnScope.HomeContent(
    status: HomeStatus,
    headsetConnected: Boolean,
    onDemoCommand: () -> Unit,
    onTogglePause: () -> Unit,
    onStartListening: () -> Unit,
) {
    val copy = status.statusCopy()
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VisorText(text = stringResource(R.string.app_name), style = VisorType.Brand)
            StatusChip(
                text = stringResource(
                    if (headsetConnected) R.string.home_headset_connected else R.string.home_headset_disconnected,
                ),
                dotOn = headsetConnected,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            MicMark(
                tone = copy.tone,
                onClick = onDemoCommand.takeIf { status == HomeStatus.Standby },
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Eyebrow(text = stringResource(copy.eyebrow), color = copy.tone)
                ScreenTitle(
                    text = stringResource(copy.title),
                    style = VisorType.Display,
                    textAlign = TextAlign.Center,
                )
                VisorText(
                    text = stringResource(copy.body),
                    style = VisorType.Body,
                    modifier = Modifier.widthIn(max = 290.dp),
                    color = VisorColors.TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        when (status) {
            HomeStatus.Standby, HomeStatus.Error -> SecondaryButton(
                text = stringResource(R.string.home_pause_listening),
                onClick = onTogglePause,
                height = 64.dp,
                borderColor = VisorColors.Border,
                textStyle = VisorType.ButtonLarge,
                icon = R.drawable.ic_pause,
            )
            HomeStatus.Paused -> SecondaryButton(
                text = stringResource(R.string.home_resume_listening),
                onClick = onTogglePause,
                height = 64.dp,
                borderColor = VisorColors.Border,
                textStyle = VisorType.ButtonLarge,
                icon = R.drawable.ic_mic,
            )
            HomeStatus.Stopped -> PrimaryButton(
                text = stringResource(R.string.home_start_listening),
                onClick = onStartListening,
            )
            HomeStatus.Thinking, HomeStatus.NeedsUnlock -> Spacer(Modifier.height(64.dp))
        }
    }
}

@Composable
private fun MicMark(tone: Color, onClick: (() -> Unit)?) {
    val demoLabel = stringResource(R.string.home_demo_command)
    val click = if (onClick != null) {
        Modifier.clickable(onClickLabel = demoLabel, role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .size(184.dp)
            .border(1.dp, VisorColors.Border)
            .then(click),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(132.dp)
                .background(VisorColors.Surface)
                .border(2.dp, tone),
            contentAlignment = Alignment.Center,
        ) {
            VisorIcon(
                icon = R.drawable.ic_mic,
                tint = tone,
                size = 52.dp,
                contentDescription = if (onClick != null) demoLabel else null,
            )
        }
    }
}

@Composable
private fun HomePreview(status: HomeStatus) {
    Column(Modifier.fillMaxSize()) {
        HomeContent(
            status = status,
            headsetConnected = true,
            onDemoCommand = {},
            onTogglePause = {},
            onStartListening = {},
        )
    }
}

@VisorPreview
@Composable
private fun HomeStandbyPreview() = HomePreview(HomeStatus.Standby)

@VisorPreview
@Composable
private fun HomePausedPreview() = HomePreview(HomeStatus.Paused)

@VisorPreview
@Composable
private fun HomeStoppedPreview() = HomePreview(HomeStatus.Stopped)

@VisorPreview
@Composable
private fun HomeThinkingPreview() = HomePreview(HomeStatus.Thinking)

@VisorPreview
@Composable
private fun HomeErrorPreview() = HomePreview(HomeStatus.Error)

@VisorPreview
@Composable
private fun HomeNeedsUnlockPreview() = HomePreview(HomeStatus.NeedsUnlock)
