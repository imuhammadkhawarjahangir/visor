package ashborne.visor.ui.screens.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupUiStateTest {

    @Test
    fun countsDoneItemsAndPicksTheFirstOpenOneAsNext() {
        val state = SetupUiState(done = setOf(SetupItem.Microphone, SetupItem.BackgroundService))
        assertEquals(2, state.doneCount)
        assertEquals(SetupItem.entries.size, state.total)
        assertEquals(SetupItem.CallsAndTexts, state.next)
    }

    @Test
    fun cannotStartUntilEveryEssentialItemIsDone() {
        var state = SetupUiState(done = setOf(SetupItem.Microphone, SetupItem.BackgroundService))
        assertFalse(state.canStart)
        state = state.complete(SetupItem.ClaudeApiKey)
        assertFalse(state.canStart)
        state = state.complete(SetupItem.PicovoiceKey)
        assertTrue(state.canStart)
    }

    @Test
    fun optionalItemsDoNotBlockStarting() {
        val essentials = SetupItem.entries.filter { it.essential }.toSet()
        val state = SetupUiState(done = essentials)
        assertTrue(state.canStart)
        assertEquals(SetupItem.CallsAndTexts, state.next)
    }

    @Test
    fun essentialItemsMatchTheSpec() {
        val essentials = SetupItem.entries.filter { it.essential }.toSet()
        assertEquals(
            setOf(SetupItem.Microphone, SetupItem.BackgroundService, SetupItem.ClaudeApiKey, SetupItem.PicovoiceKey),
            essentials,
        )
    }

    @Test
    fun nextIsNullWhenEverythingIsDone() {
        val state = SetupUiState(done = SetupItem.entries.toSet())
        assertNull(state.next)
        assertEquals(state.total, state.doneCount)
    }
}
