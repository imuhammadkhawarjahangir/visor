package ashborne.visor.ui.fake

import ashborne.visor.ui.screens.ActivityStatus
import ashborne.visor.ui.screens.AskBefore
import ashborne.visor.ui.screens.HomeStatus
import ashborne.visor.ui.screens.setup.SetupItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class FakeAppStateTest {

    private val state = FakeAppState(now = { LocalTime.of(9, 30) })

    @Test
    fun demoCommandRunsThroughListeningThinkingAndConfirming() {
        state.startDemoCommand()
        assertTrue(state.session is SessionState.Listening)
        state.finishSpeaking()
        assertEquals(SessionState.Thinking, state.session)
        assertEquals(HomeStatus.Thinking, state.homeStatus)
        state.askForConfirmation()
        assertTrue(state.session is SessionState.Confirming)
    }

    @Test
    fun sendingLogsASentEntryAndReturnsToStandby() {
        val before = state.activity.size
        reachConfirmation()
        state.send()
        assertEquals(SessionState.Standby, state.session)
        assertEquals(before + 1, state.activity.size)
        val entry = state.activity.last()
        assertEquals(ActivityStatus.Sent, entry.status)
        assertEquals("09:30", entry.time)
    }

    @Test
    fun cancellingAConfirmationLogsACancelledEntry() {
        reachConfirmation()
        state.cancel()
        assertEquals(SessionState.Standby, state.session)
        assertEquals(ActivityStatus.Cancelled, state.activity.last().status)
    }

    @Test
    fun cancellingWhileListeningLogsNothing() {
        val before = state.activity.size
        state.startDemoCommand()
        state.cancel()
        assertEquals(SessionState.Standby, state.session)
        assertEquals(before, state.activity.size)
    }

    @Test
    fun pausedSessionIgnoresTheDemoCommandUntilResumed() {
        state.togglePause()
        assertEquals(HomeStatus.Paused, state.homeStatus)
        state.startDemoCommand()
        assertEquals(SessionState.Paused, state.session)
        state.togglePause()
        assertEquals(SessionState.Standby, state.session)
    }

    @Test
    fun stoppingFridayTurnsItOffUntilStartListening() {
        state.stopFriday()
        assertEquals(SessionState.Stopped, state.session)
        assertEquals(HomeStatus.Stopped, state.homeStatus)
        state.startListening()
        assertEquals(SessionState.Standby, state.session)
    }

    @Test
    fun stoppedFridayIgnoresPauseAndTheDemoCommand() {
        state.stopFriday()
        state.togglePause()
        state.startDemoCommand()
        assertEquals(SessionState.Stopped, state.session)
    }

    @Test
    fun startListeningOnlyLeavesTheStoppedState() {
        state.togglePause()
        state.startListening()
        assertEquals(SessionState.Paused, state.session)
    }

    @Test
    fun forgettingAMemoryRemovesOnlyThatEntry() {
        val entry = state.memories.first()
        val before = state.memories.size
        state.forget(entry)
        assertEquals(before - 1, state.memories.size)
        assertFalse(entry in state.memories)
    }

    @Test
    fun askBeforeSwitchesUpdateSettings() {
        state.setAskBefore(AskBefore.MusicAndMaps, true)
        assertTrue(AskBefore.MusicAndMaps in state.settings.askBefore)
        state.setAskBefore(AskBefore.Messages, false)
        assertFalse(AskBefore.Messages in state.settings.askBefore)
    }

    @Test
    fun completingASetupItemMarksItDone() {
        state.completeSetupItem(SetupItem.ClaudeApiKey)
        assertTrue(SetupItem.ClaudeApiKey in state.setup.done)
    }

    private fun reachConfirmation() {
        state.startDemoCommand()
        state.finishSpeaking()
        state.askForConfirmation()
    }
}
