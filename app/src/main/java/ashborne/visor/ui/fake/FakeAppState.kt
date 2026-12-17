package ashborne.visor.ui.fake

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ashborne.visor.ui.screens.ActivityEntry
import ashborne.visor.ui.screens.ActivityStatus
import ashborne.visor.ui.screens.AskBefore
import ashborne.visor.ui.screens.ConfirmRequest
import ashborne.visor.ui.screens.HomeStatus
import ashborne.visor.ui.screens.MemoryEntry
import ashborne.visor.ui.screens.setup.SetupItem
import java.time.LocalTime
import java.time.format.DateTimeFormatter

sealed interface SessionState {
    data object Standby : SessionState
    data object Paused : SessionState
    data object Stopped : SessionState
    data class Listening(val transcript: String) : SessionState
    data object Thinking : SessionState
    data class Confirming(val request: ConfirmRequest) : SessionState
}

class FakeAppState(private val now: () -> LocalTime = LocalTime::now) : ViewModel() {
    var setup by mutableStateOf(FakeData.setup)
        private set
    var session by mutableStateOf<SessionState>(SessionState.Standby)
        private set
    var settings by mutableStateOf(FakeData.settings)
        private set
    val activity = mutableStateListOf<ActivityEntry>().apply { addAll(FakeData.activity) }
    val memories = mutableStateListOf<MemoryEntry>().apply { addAll(FakeData.memories) }

    val homeStatus: HomeStatus
        get() = when (session) {
            SessionState.Paused -> HomeStatus.Paused
            SessionState.Stopped -> HomeStatus.Stopped
            SessionState.Thinking -> HomeStatus.Thinking
            else -> HomeStatus.Standby
        }

    fun completeSetupItem(item: SetupItem) {
        setup = setup.complete(item)
    }

    fun startDemoCommand() {
        if (session == SessionState.Standby) {
            session = SessionState.Listening(FakeData.DEMO_TRANSCRIPT)
        }
    }

    fun finishSpeaking() {
        if (session is SessionState.Listening) {
            session = SessionState.Thinking
        }
    }

    fun askForConfirmation() {
        if (session == SessionState.Thinking) {
            session = SessionState.Confirming(FakeData.demoRequest)
        }
    }

    fun send() {
        if (session is SessionState.Confirming) {
            log(FakeData.DEMO_SENT, ActivityStatus.Sent)
            session = SessionState.Standby
        }
    }

    fun cancel() {
        when (session) {
            is SessionState.Confirming -> {
                log(FakeData.DEMO_CANCELLED, ActivityStatus.Cancelled)
                session = SessionState.Standby
            }
            is SessionState.Listening -> session = SessionState.Standby
            else -> Unit
        }
    }

    fun togglePause() {
        session = when (session) {
            SessionState.Standby -> SessionState.Paused
            SessionState.Paused -> SessionState.Standby
            else -> session
        }
    }

    fun stopFriday() {
        session = SessionState.Stopped
    }

    fun startListening() {
        if (session == SessionState.Stopped) {
            session = SessionState.Standby
        }
    }

    fun forget(entry: MemoryEntry) {
        memories.remove(entry)
    }

    fun setAskBefore(item: AskBefore, enabled: Boolean) {
        val askBefore = if (enabled) settings.askBefore + item else settings.askBefore - item
        settings = settings.copy(askBefore = askBefore)
    }

    fun setUnlockForTasks(enabled: Boolean) {
        settings = settings.copy(unlockForTasks = enabled)
    }

    private fun log(did: String, status: ActivityStatus) {
        activity += ActivityEntry(now().format(TimeFormat), FakeData.DEMO_HEARD, did, status)
    }

    private companion object {
        val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
