package ashborne.visor.ui.screens.setup

import androidx.annotation.StringRes
import ashborne.visor.R

enum class SetupItem(
    @StringRes val title: Int,
    @StringRes val detail: Int,
    @StringRes val action: Int,
    @StringRes val doneLabel: Int,
    val essential: Boolean,
) {
    Microphone(
        R.string.setup_microphone, R.string.setup_microphone_detail,
        R.string.setup_action_allow, R.string.setup_status_granted, essential = true,
    ),
    BackgroundService(
        R.string.setup_background_service, R.string.setup_background_service_detail,
        R.string.setup_action_allow, R.string.setup_status_granted, essential = true,
    ),
    CallsAndTexts(
        R.string.setup_calls_and_texts, R.string.setup_calls_and_texts_detail,
        R.string.setup_action_allow, R.string.setup_status_granted, essential = false,
    ),
    NotificationAccess(
        R.string.setup_notification_access, R.string.setup_notification_access_detail,
        R.string.setup_action_allow, R.string.setup_status_granted, essential = false,
    ),
    Accessibility(
        R.string.setup_accessibility, R.string.setup_accessibility_detail,
        R.string.setup_action_allow, R.string.setup_status_granted, essential = false,
    ),
    BatteryLimits(
        R.string.setup_battery_limits, R.string.setup_battery_limits_detail,
        R.string.setup_action_allow, R.string.setup_status_granted, essential = false,
    ),
    TrustedHeadphones(
        R.string.setup_trusted_headphones, R.string.setup_trusted_headphones_detail,
        R.string.setup_action_choose, R.string.setup_status_chosen, essential = false,
    ),
    ClaudeApiKey(
        R.string.setup_claude_key, R.string.setup_claude_key_detail,
        R.string.setup_action_add, R.string.setup_status_added, essential = true,
    ),
    PicovoiceKey(
        R.string.setup_picovoice_key, R.string.setup_picovoice_key_detail,
        R.string.setup_action_add, R.string.setup_status_added, essential = true,
    ),
}

data class SetupUiState(val done: Set<SetupItem> = emptySet()) {
    val items: List<SetupItem> get() = SetupItem.entries
    val doneCount: Int get() = items.count { it in done }
    val total: Int get() = items.size
    val next: SetupItem? get() = items.firstOrNull { it !in done }
    val canStart: Boolean get() = items.filter { it.essential }.all { it in done }

    fun complete(item: SetupItem): SetupUiState = copy(done = done + item)
}
