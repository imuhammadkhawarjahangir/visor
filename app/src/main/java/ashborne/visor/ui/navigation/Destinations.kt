package ashborne.visor.ui.navigation

import androidx.navigation3.runtime.NavKey
import ashborne.visor.ui.components.VisorTab
import kotlinx.serialization.Serializable

@Serializable
data object Setup : NavKey

@Serializable
data object Home : NavKey

@Serializable
data object Activity : NavKey

@Serializable
data object Settings : NavKey

@Serializable
data object Memory : NavKey

fun VisorTab.key(): NavKey = when (this) {
    VisorTab.Home -> Home
    VisorTab.Activity -> Activity
    VisorTab.Settings -> Settings
}

fun MutableList<NavKey>.finishSetup() {
    clear()
    add(Home)
}

fun MutableList<NavKey>.showTab(tab: VisorTab) {
    clear()
    add(Home)
    if (tab != VisorTab.Home) add(tab.key())
}

fun MutableList<NavKey>.openMemory() {
    if (lastOrNull() != Memory) add(Memory)
}

fun MutableList<NavKey>.goBack(): Boolean {
    if (size <= 1) return false
    removeAt(lastIndex)
    return true
}
