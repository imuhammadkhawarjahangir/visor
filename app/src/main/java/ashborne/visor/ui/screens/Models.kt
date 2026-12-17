package ashborne.visor.ui.screens

enum class HomeStatus { Standby, Paused, Stopped, Thinking, Error, NeedsUnlock }

enum class ActivityStatus { Done, Sent, Cancelled }

data class ActivityEntry(
    val time: String,
    val heard: String,
    val did: String,
    val status: ActivityStatus,
)

enum class MemoryGroup { People, Defaults }

data class MemoryEntry(
    val phrase: String,
    val meaning: String,
    val group: MemoryGroup,
)

data class ConfirmRequest(
    val contactName: String,
    val channel: String,
    val message: String,
)

enum class AskBefore { Messages, Calls, MusicAndMaps }

data class SettingsUiState(
    val wakePhrase: String,
    val askBefore: Set<AskBefore>,
    val trustedHeadphones: String?,
    val unlockForTasks: Boolean,
    val pinSet: Boolean,
    val modelName: String,
    val apiKeySaved: Boolean,
)
