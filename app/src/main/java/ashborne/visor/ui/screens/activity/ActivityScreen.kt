package ashborne.visor.ui.screens.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ashborne.visor.R
import ashborne.visor.ui.components.Panel
import ashborne.visor.ui.components.ScreenTitle
import ashborne.visor.ui.components.VisorPreview
import ashborne.visor.ui.components.VisorText
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.screens.ActivityEntry
import ashborne.visor.ui.screens.ActivityStatus
import ashborne.visor.ui.theme.VisorColors
import ashborne.visor.ui.theme.VisorType

@Composable
fun ColumnScope.ActivityContent(entries: List<ActivityEntry>) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ScreenTitle(text = stringResource(R.string.activity_title))
            VisorText(
                text = pluralStringResource(R.plurals.activity_summary, entries.size, entries.size),
                style = VisorType.Body,
                color = VisorColors.TextSecondary,
            )
        }
        if (entries.isEmpty()) {
            VisorText(
                text = stringResource(R.string.activity_empty),
                style = VisorType.Body,
                color = VisorColors.TextSecondary,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries) { entry -> ActivityCard(entry) }
            }
        }
    }
}

@Composable
private fun ActivityCard(entry: ActivityEntry) {
    val (label, color) = when (entry.status) {
        ActivityStatus.Done -> R.string.activity_status_done to VisorColors.TextTertiary
        ActivityStatus.Sent -> R.string.activity_status_sent to VisorColors.Accent
        ActivityStatus.Cancelled -> R.string.activity_status_cancelled to VisorColors.TextSecondary
    }
    Panel(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            VisorText(text = entry.time, style = VisorType.Caption, color = VisorColors.TextSecondary)
            StatusLabel(text = stringResource(label), color = color)
        }
        VisorText(text = stringResource(R.string.quoted, entry.heard), style = VisorType.RowTitle)
        VisorText(text = entry.did, style = VisorType.Caption, color = VisorColors.TextSecondary)
    }
}

@Composable
private fun StatusLabel(text: String, color: Color) {
    VisorText(text = text, style = VisorType.CaptionStrong, color = color)
}

@VisorPreview
@Composable
private fun ActivityPreview() {
    Column(Modifier.fillMaxSize()) { ActivityContent(entries = FakeData.activity) }
}

@VisorPreview
@Composable
private fun ActivityEmptyPreview() {
    Column(Modifier.fillMaxSize()) { ActivityContent(entries = emptyList()) }
}
