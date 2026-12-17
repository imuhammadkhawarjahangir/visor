package ashborne.visor.ui.navigation

import androidx.navigation3.runtime.NavKey
import ashborne.visor.ui.components.VisorTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackStackTest {

    private fun stackOf(vararg keys: NavKey): MutableList<NavKey> = mutableListOf(*keys)

    @Test
    fun finishSetupReplacesSetupWithHome() {
        val stack = stackOf(Setup)
        stack.finishSetup()
        assertEquals(listOf(Home), stack)
    }

    @Test
    fun showTabKeepsHomeUnderOtherTabs() {
        val stack = stackOf(Home)
        stack.showTab(VisorTab.Activity)
        assertEquals(listOf(Home, Activity), stack)
    }

    @Test
    fun showHomeTabLeavesOnlyHome() {
        val stack = stackOf(Home, Settings, Memory)
        stack.showTab(VisorTab.Home)
        assertEquals(listOf(Home), stack)
    }

    @Test
    fun switchingTabsDropsMemory() {
        val stack = stackOf(Home, Settings, Memory)
        stack.showTab(VisorTab.Activity)
        assertEquals(listOf(Home, Activity), stack)
    }

    @Test
    fun openMemoryAddsItOnce() {
        val stack = stackOf(Home, Settings)
        stack.openMemory()
        stack.openMemory()
        assertEquals(listOf(Home, Settings, Memory), stack)
    }

    @Test
    fun goBackPopsUntilOneEntryRemains() {
        val stack = stackOf(Home, Settings, Memory)
        assertTrue(stack.goBack())
        assertEquals(listOf(Home, Settings), stack)
        assertTrue(stack.goBack())
        assertFalse(stack.goBack())
        assertEquals(listOf(Home), stack)
    }

    @Test
    fun everyTabMapsToItsKey() {
        assertEquals(Home, VisorTab.Home.key())
        assertEquals(Activity, VisorTab.Activity.key())
        assertEquals(Settings, VisorTab.Settings.key())
    }
}
