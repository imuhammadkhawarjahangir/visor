package ashborne.visor.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import ashborne.visor.ui.components.BottomNavBar
import ashborne.visor.ui.components.VisorTab
import ashborne.visor.ui.fake.FakeAppState
import ashborne.visor.ui.fake.FakeData
import ashborne.visor.ui.fake.SessionState
import ashborne.visor.ui.screens.activity.ActivityContent
import ashborne.visor.ui.screens.home.HomeContent
import ashborne.visor.ui.screens.memory.MemoryScreen
import ashborne.visor.ui.screens.session.ConfirmScreen
import ashborne.visor.ui.screens.session.ListeningScreen
import ashborne.visor.ui.screens.settings.SettingsContent
import ashborne.visor.ui.screens.setup.SetupScreen
import ashborne.visor.ui.theme.VisorColors
import kotlinx.coroutines.delay

@Composable
fun VisorApp() {
    val state = viewModel { FakeAppState() }
    val backStack = rememberNavBackStack(Setup)
    val session = state.session

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VisorColors.Background)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.union(WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom)),
            ),
    ) {
        when (session) {
            is SessionState.Listening -> ListeningScreen(
                transcript = session.transcript,
                levels = FakeData.voiceLevels,
                onCancel = state::cancel,
            )
            is SessionState.Confirming -> ConfirmScreen(
                request = session.request,
                onSend = state::send,
                onCancel = state::cancel,
            )
            else -> NavDisplay(
                backStack = backStack,
                onBack = { backStack.goBack() },
                entryProvider = entryProvider {
                    entry<Setup> {
                        SetupScreen(
                            state = state.setup,
                            onItemAction = state::completeSetupItem,
                            onStartListening = { backStack.finishSetup() },
                        )
                    }
                    entry<Home> {
                        TabScaffold(VisorTab.Home, onSelect = { backStack.showTab(it) }) {
                            HomeContent(
                                status = state.homeStatus,
                                headsetConnected = true,
                                onDemoCommand = state::startDemoCommand,
                                onTogglePause = state::togglePause,
                                onStartListening = state::startListening,
                            )
                        }
                    }
                    entry<Activity> {
                        TabScaffold(VisorTab.Activity, onSelect = { backStack.showTab(it) }) {
                            ActivityContent(entries = state.activity)
                        }
                    }
                    entry<Settings> {
                        TabScaffold(VisorTab.Settings, onSelect = { backStack.showTab(it) }) {
                            SettingsContent(
                                state = state.settings,
                                memoryCount = state.memories.size,
                                onAskBeforeChange = state::setAskBefore,
                                onUnlockForTasksChange = state::setUnlockForTasks,
                                onOpenMemory = { backStack.openMemory() },
                                onStopFriday = state::stopFriday,
                            )
                        }
                    }
                    entry<Memory> {
                        MemoryScreen(
                            entries = state.memories,
                            onBack = { backStack.goBack() },
                            onForget = state::forget,
                            onAdd = {},
                        )
                    }
                },
            )
        }
    }

    BackHandler(enabled = session is SessionState.Listening || session is SessionState.Confirming) {
        state.cancel()
    }

    LaunchedEffect(session) {
        when (session) {
            is SessionState.Listening -> {
                delay(DEMO_LISTENING_MS)
                state.finishSpeaking()
            }
            SessionState.Thinking -> {
                delay(DEMO_THINKING_MS)
                state.askForConfirmation()
            }
            else -> Unit
        }
    }
}

@Composable
private fun TabScaffold(
    selected: VisorTab,
    onSelect: (VisorTab) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp),
    ) {
        content()
        Spacer(Modifier.height(14.dp))
        BottomNavBar(selected = selected, onSelect = onSelect)
    }
}

private const val DEMO_LISTENING_MS = 2_500L
private const val DEMO_THINKING_MS = 1_200L
