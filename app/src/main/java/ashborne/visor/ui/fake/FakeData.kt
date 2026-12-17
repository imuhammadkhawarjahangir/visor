package ashborne.visor.ui.fake

import ashborne.visor.ui.screens.ActivityEntry
import ashborne.visor.ui.screens.ActivityStatus
import ashborne.visor.ui.screens.AskBefore
import ashborne.visor.ui.screens.ConfirmRequest
import ashborne.visor.ui.screens.MemoryEntry
import ashborne.visor.ui.screens.MemoryGroup
import ashborne.visor.ui.screens.SettingsUiState
import ashborne.visor.ui.screens.setup.SetupItem
import ashborne.visor.ui.screens.setup.SetupUiState

object FakeData {
    val setup = SetupUiState(done = setOf(SetupItem.Microphone, SetupItem.BackgroundService))

    val activity = listOf(
        ActivityEntry("08:42", "Play my favourite playlist", "Opened SoundCloud and started the playlist", ActivityStatus.Done),
        ActivityEntry("08:47", "Next track", "Skipped to the next song", ActivityStatus.Done),
        ActivityEntry("08:55", "Message Sam, running late", "Sent on WhatsApp after you said yes", ActivityStatus.Sent),
        ActivityEntry("09:03", "Call the office", "You said no, nothing was dialled", ActivityStatus.Cancelled),
        ActivityEntry("09:10", "Take me home", "Opened Maps and started the route", ActivityStatus.Done),
    )

    val memories = listOf(
        MemoryEntry("Sam", "Sam Carter, on WhatsApp", MemoryGroup.People),
        MemoryEntry("The office", "Work landline, phone call", MemoryGroup.People),
        MemoryEntry("Music", "Opens SoundCloud", MemoryGroup.Defaults),
        MemoryEntry("My favourite playlist", "The playlist called Night Run", MemoryGroup.Defaults),
        MemoryEntry("Home", "Saved address, opens in Maps", MemoryGroup.Defaults),
    )

    val settings = SettingsUiState(
        wakePhrase = "Hey Friday",
        askBefore = setOf(AskBefore.Messages, AskBefore.Calls),
        trustedHeadphones = null,
        unlockForTasks = false,
        pinSet = false,
        modelName = "Claude",
        apiKeySaved = true,
    )

    const val DEMO_TRANSCRIPT = "Message Sam on WhatsApp, I’m running ten minutes late"
    const val DEMO_HEARD = "Message Sam, running late"

    val demoRequest = ConfirmRequest(
        contactName = "Sam",
        channel = "WhatsApp message",
        message = "I’m running ten minutes late.",
    )

    const val DEMO_SENT = "Sent on WhatsApp after you said yes"
    const val DEMO_CANCELLED = "You said no, nothing was sent"

    val voiceLevels = listOf(18, 34, 58, 82, 46, 70, 96, 62, 88, 40, 66, 30, 52, 24, 14).map { it / 96f }
}
