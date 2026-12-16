# Visor: technical specification

Build brief for a coding agent. Read the whole document before writing code.

## 1. What this is

Visor is a personal Android app that lets its owner control his phone by voice, hands-free, without taking it out. He has Bluetooth noise-cancelling headphones in, and the phone is locked in his pocket or bag.

He says the wake phrase **"Hey Friday"**, then a command. The assistant (called Friday) works out what he wants using the Claude API with tool calling, and the app carries it out: play music, skip a track, send a WhatsApp message, call someone, start navigation.

- **App name:** Visor
- **Assistant name:** Friday
- **Wake phrase:** "Hey Friday"
- **Audience:** one user, one phone, installed directly (not Play Store)
- **Language:** English commands and replies

### Not in scope

- Play Store release, multi-user accounts, a backend server, iOS
- Any UI the user needs to look at to give a command. Voice is the interface; the screens are for setup and review.

## 2. Decisions already made

Do not revisit these without asking.

| Area | Decision |
|---|---|
| Language | Kotlin, native Android |
| UI | Jetpack Compose, single activity |
| Wake word | Picovoice Porcupine Android SDK, on-device, custom wake phrase "Hey Friday" |
| Speech to text | Android `SpeechRecognizer` (prefer on-device recogniser). Keep it behind an interface so Whisper can replace it later |
| Brain | Claude Messages API with tool use, called directly from the phone |
| Text to speech | Android `TextToSpeech` |
| API key | A standard Claude API key from the owner's Claude Console organization, funded by the monthly API credit included in his Max plan. Entered by the user in the app, stored encrypted on the device. No proxy server |
| Subscription sign-in | Not used. Do not implement Claude account login or send a subscription OAuth token to the API. Anthropic does not support that in third-party apps |
| Memory | One Markdown file in app-private storage, injected into the system prompt |
| Confirmation | Required before sending messages and making calls. Not required for music and maps. User can change each in Settings |
| Lock screen | Full control through the lock screen only while one chosen pair of headphones is connected |

## 3. Architecture

```
Headset mic
   │
   ▼
ListeningService (foreground, type microphone)
   │  Porcupine hears "Hey Friday"
   ▼
SpeechCapture ──► transcript
   │
   ▼
AgentLoop ──► Claude API (system prompt + memory + recent turns + tools)
   │              │
   │  tool_use ◄──┘
   ▼
ToolExecutor ──► ConfirmationGate (read back, wait for yes/no)
   │
   ├─ MediaController        (media sessions, volume)
   ├─ TelephonyController    (calls, SMS)
   ├─ NotificationController (reply to incoming messages)
   ├─ IntentLauncher         (open apps, maps, WhatsApp deep links)
   ├─ ScreenDriver           (AccessibilityService: read screen, tap, type)
   ├─ LockController         (trusted headset check, unlock, relock)
   └─ MemoryStore            (remember / forget)
   │
   ▼
tool_result ──► AgentLoop ──► final text ──► TextToSpeech ──► headset
   │
   ▼
ActivityLog (Room)
```

### Suggested module layout

Single Gradle module, packages by responsibility:

```
app/
  ui/            Compose screens, theme, navigation
  service/       ListeningService, VisorAccessibilityService, VisorNotificationListener
  voice/         WakeWordEngine, SpeechCapture, Speaker
  agent/         AgentLoop, ClaudeClient, ToolRegistry, SystemPromptBuilder
  tools/         one file per tool, ToolExecutor, ConfirmationGate
  device/        MediaController, TelephonyController, IntentLauncher, ScreenDriver, LockController
  memory/        MemoryStore
  data/          Room database (activity log), DataStore (settings), SecretStore (Keystore)
```

Use Hilt for dependency injection, Kotlin coroutines and Flow throughout, OkHttp plus kotlinx.serialization for the API client.

## 4. Voice pipeline

### 4.1 Session states

`Idle → Standby → Listening → Thinking → Acting → (Confirming) → Speaking → Standby`

Expose the current state as a `StateFlow` from `ListeningService`. The Home and Listening screens render from it.

### 4.2 Foreground service

- `ListeningService` is a foreground service with `foregroundServiceType="microphone"`.
- It must be started while the app is visible. The "Start listening" button on Setup and the Home screen do this. Android does not allow a microphone service to start from the background.
- Persistent notification with two actions: Pause listening, Stop Friday.
- Ask the user to exempt the app from battery optimisation, otherwise the system may kill the service while it is in use.

### 4.3 Wake word

- Porcupine runs continuously in the service on 16 kHz mono PCM.
- The "Hey Friday" keyword file is trained in the Picovoice Console as the full two-word phrase and shipped in `assets/`. A phrase triggers by accident less often than a single word. Porcupine also needs an access key. Treat it like the API key: entered in Setup or supplied through `local.properties`, never committed.
- On detection: play a short earcon, stop Porcupine, start speech capture.

### 4.4 Speech capture

- Use `SpeechRecognizer`, preferring `createOnDeviceSpeechRecognizer` when available.
- End of speech by silence. Hard cap of 15 seconds.
- Cancel words: "never mind", "cancel". These end the session with no API call.
- Wrap it in an interface:

```kotlin
interface SpeechCapture {
    suspend fun listen(): SpeechResult   // Transcript(text) | Cancelled | NoSpeech | Error
}
```

### 4.5 Audio routing

- Input comes from the Bluetooth headset mic, for the wake phrase as well as the command. The phone mic is muffled in a pocket. Select the headset with `AudioManager.setCommunicationDevice` when the service starts listening, and clear it when listening is paused or stopped.
- Decided: the headset mic stays open for as long as Friday is listening, so the wake phrase is heard reliably. The owner accepts the trade-off: while a Bluetooth headset's mic is open, the headset plays all audio at call quality, so music sounds flatter than usual. If that turns out to matter, the fallback is to listen for the wake phrase on the phone mic and open the headset mic only for the command.
- Request transient audio focus with ducking while Friday listens and speaks.

### 4.6 Speaking

- `TextToSpeech` routed to the headset.
- Replies are short. One sentence for a result, one question for a confirmation.

## 5. The agent

### 5.1 API call

- Endpoint: `POST https://api.anthropic.com/v1/messages` with tool use.
- Model id is a setting, not a constant. Default to the current fastest Claude model, since latency matters more than depth here. Check `https://docs.claude.com` for current model ids and the current tool-use request format before writing the client.
- Authentication is the `x-api-key` header with the key from Setup. The owner creates this key himself in Claude Console, in the organization linked to his Max plan, so usage draws from the plan's monthly API credit. Nothing in the app needs to know about the plan.
- The credit is a fixed monthly amount that does not roll over. Keep requests small: short system prompt, capped memory file, compact `read_screen` outlines. Log input and output token counts per command in the activity log so spend is visible.
- If the API returns a billing or credit error, Friday says "Claude credit has run out" rather than a generic failure.
- `max_tokens` small (about 500). Timeout 15 seconds. On failure Friday says "I couldn't reach Claude" and returns to Standby.

### 5.2 Loop

1. Build the request: system prompt, long-term memory, short-term turns, tool definitions, the new transcript.
2. If the response contains `tool_use`, run each tool through `ToolExecutor`, append `tool_result`, call again.
3. Stop when the response is plain text. Speak it.
4. Cap at 8 tool rounds per command. If the cap is hit, say what was and wasn't done.

### 5.3 Context

- **Short-term:** keep the turns of the current exchange so follow-ups work ("actually make it fifteen minutes"). Clear after 2 minutes without a wake word.
- **Long-term:** contents of the memory file (section 8), placed in the system prompt.

### 5.4 System prompt requirements

- You are Friday, a hands-free voice assistant. The user cannot see or touch the phone.
- Act through tools. Never claim to have done something without a successful tool result.
- Replies are spoken aloud: one short sentence, no lists, no formatting.
- If a contact or app is ambiguous, ask one short question instead of guessing.
- Use the memory section to resolve names and defaults.
- Never store or repeat passwords, PINs or card numbers.

### 5.5 Tools

Each tool has a JSON schema, a `requiresScreen` value (no, yes, or fallback only), the permissions it needs from section 9, and a `confirmation` category.

| Tool | Parameters | Needs unlocked screen | Confirmation |
|---|---|---|---|
| `media_control` | `action`: play, pause, next, previous | No | None |
| `set_volume` | `level` 0–100 or `direction`: up, down | No | None |
| `play_music` | `query`, optional `app` | Fallback only | Music and maps |
| `open_app` | `name` | Yes | None |
| `navigate_to` | `destination` | Yes | Music and maps |
| `place_call` | `contact` | No | Calls |
| `send_sms` | `contact`, `text` | No | Messages |
| `send_whatsapp` | `contact`, `text` | Yes | Messages |
| `reply_to_notification` | `text`, optional `contact` | No | Messages |
| `read_notifications` | optional `app` | No | None |
| `read_screen` | none | Yes | None |
| `tap` | `target` (visible text or description) | Yes | None |
| `type_text` | `text` | Yes | None |
| `remember` | `text` | No | None |
| `forget` | `text` | No | None |

Notes:

- `read_screen`, `tap` and `type_text` are the general fallback for anything without a dedicated tool. `read_screen` returns a compact text outline of the accessibility tree (role, text, clickable), capped in size.
- `tap` must refuse to press buttons whose label matches send, pay, buy, delete or confirm unless the current command already passed the confirmation gate. This stops the model from sending a message through generic taps and skipping confirmation.
- Tools never receive the lock PIN. Unlocking is not a tool. `ToolExecutor` does it automatically (section 7).
- `play_music` tries the locked-safe path first: `playFromSearch` on the music app's media session. The app is the one named in the command, else the memory default for "music", else the most recently active media session. If that app has no active session, connect to its media browser service, if it has one, to get a session. Only when both fail does it fall back to the screen (open the app and drive its search), and `ToolExecutor` then applies the unlock rule in section 7.3 exactly as for a `requiresScreen` tool.
- `reply_to_notification` replies through the reply action of a message notification. With `contact`, it uses the newest notification from that sender or conversation. Without it, it uses the newest one only if a single conversation has replyable notifications. If several do, it returns `ambiguous` with their sender names and Friday asks which one. If nothing matches, it returns `no_matching_notification` and the model can use `send_whatsapp` or `send_sms` instead.
- If a permission a tool needs is missing, `ToolExecutor` returns `permission_missing` with the name of its Setup row, and Friday says, for example, "I need Calls and texts for that. You can turn it on in Visor setup."

### 5.6 Confirmation gate

Confirmation is enforced in app code, not left to the model.

1. `ToolExecutor` checks the tool's category against the user's settings.
2. If confirmation is on, Friday reads the action back: "Message Sam on WhatsApp: I'm running ten minutes late. Send it?"
3. The app listens for a short answer. Yes words: yes, send, do it. No words: no, cancel, stop. Anything else or 8 seconds of silence counts as no.
4. The Confirm screen shows the same thing with large Send and Cancel buttons, for when the phone is in hand.
5. The outcome is returned to the model as the tool result (`sent` or `cancelled_by_user`).

## 6. Device control

### 6.1 Works with the phone locked

- **Media:** `MediaSessionManager.getActiveSessions` (requires the notification listener) and transport controls. Fall back to dispatching media key events.
- **Volume:** `AudioManager`.
- **Music by name:** `playFromSearch` through the music app's media session (see `play_music` in 5.5). The screen is only a fallback.
- **Calls:** `ACTION_CALL` with `CALL_PHONE`. Resolve the contact through `READ_CONTACTS` plus memory aliases.
- **SMS:** `SmsManager`.
- **Message replies:** `VisorNotificationListener` keeps the latest messaging notifications and fires their `RemoteInput` reply action. This covers replying on WhatsApp without opening it.

### 6.2 Needs the screen

`VisorAccessibilityService` implements `ScreenDriver`:

```kotlin
interface ScreenDriver {
    suspend fun outline(): String
    suspend fun tap(target: String): Boolean
    suspend fun type(text: String): Boolean
    suspend fun waitFor(target: String, timeoutMs: Long): Boolean
    fun lockScreen()
}
```

Prefer intents and deep links, and use taps only for the last step:

- **WhatsApp to a contact:** open `https://wa.me/<number>?text=<encoded>` so the chat opens with the text filled in, wait for the send button, tap it.
- **Navigation:** `google.navigation:q=<destination>` starts guidance directly.
- **Music by name, fallback:** when the media-session path in 6.1 fails, open the music app and drive its search.
- **Open app:** launch intent from `PackageManager`.

When any screen task finishes, turn the screen off again to avoid pocket touches.

## 7. Lock screen and trusted headphones

This is the security-sensitive part. Implement it exactly as described.

### 7.1 Rule

Friday may operate through the lock screen **only while the one trusted Bluetooth headset is connected**. Otherwise only the locked-safe tools in 6.1 work, and for anything else Friday says "I can't do that with the phone locked."

### 7.2 Trusted headset

- During Setup, list bonded Bluetooth devices and let the user pick one. Store its hardware address. A second pair of the same model must not match.
- Track connection state with a `BroadcastReceiver` for ACL connect and disconnect, and re-check the live state at the moment of use. Needs `BLUETOOTH_CONNECT` (shown to the user as Nearby devices).
- On disconnect: lock the phone immediately and disable unlocking.

### 7.3 Unlocking for a task

`ToolExecutor`, before running any tool with `requiresScreen = true`:

1. If the device is already unlocked, continue.
2. If "unlock for tasks" is off or the trusted headset is not connected, return a `phone_locked` tool result.
3. Otherwise `LockController.unlock()`: wake the screen, dismiss the keyguard to reach the PIN pad, enter the PIN by tapping keypad nodes through the accessibility service, verify the keyguard is gone.
4. Run the tool.
5. When the whole command finishes, lock again with `GLOBAL_ACTION_LOCK_SCREEN`.

### 7.4 PIN handling

- Stored encrypted with an AES key held in the Android Keystore. Do not use the deprecated `EncryptedSharedPreferences`.
- Never written to the memory file, the activity log, Logcat, or any API request.
- The model has no tool that returns or accepts it.
- Entered once in Settings, with a "Test unlock" button.

### 7.5 Known limits

- After a reboot, accessibility services do not run until the user unlocks once by hand. Show this on the Home screen as "Unlock once to start Friday".
- PIN pad layout differs by manufacturer and Android version. Find keys by their text or content description, not by coordinates. A scrambled PIN pad setting must be off.
- Android's own Extend Unlock with the same headset as a trusted device reduces how often the PIN path is needed. Mention it in Setup as an optional tip.

## 8. Memory

- File: `filesDir/memory.md`. Two sections, `## People` and `## Defaults`, one entry per line:

```
## People
- "Sam" = Sam Carter, WhatsApp
- "the office" = work landline, phone call

## Defaults
- "music" = SoundCloud
- "my favourite playlist" = playlist "Night Run"
- "home" = saved address, Maps
```

- `remember` appends an entry, `forget` removes the best match. Both are also available from the Memory screen.
- Cap the file at about 50 entries. When full, Friday says so instead of silently dropping one.
- `MemoryStore` rejects entries that look like a password, PIN or card number.
- The file contents are sent to the API with every command. State this on the Memory screen.

## 9. Permissions and special access

| Access | Why | Setup row |
|---|---|---|
| `RECORD_AUDIO` | Wake phrase and commands | Microphone |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE` | Listening with the screen off | None, granted at install |
| `POST_NOTIFICATIONS` | Service notification | Background service |
| `BLUETOOTH_CONNECT` | Trusted headset check | Trusted headphones |
| `READ_CONTACTS`, `CALL_PHONE`, `SEND_SMS` | Calls and texts | Calls and texts (one request) |
| `INTERNET` | Claude API | None, granted at install |
| Accessibility service | Read and tap other apps, enter PIN, lock screen | Accessibility |
| Notification listener | Media sessions, message replies | Notification access |
| Ignore battery optimisation | Keep the service alive | Battery limits |

Sideloaded apps can be blocked from accessibility and notification access by Android's "restricted settings" protection. If the toggles are greyed out, Setup should explain how to allow restricted settings from the app's info page.

## 10. Screens

Seven screens are designed. Portrait, phone only, reference size 390 × 844. Each links to the others as noted.

### 10.1 Design tokens

| Token | Value |
|---|---|
| Background | `#0B0D10` |
| Surface | `#15191E` |
| Border | `#262C33` |
| Strong border | `#3A424B` |
| Text primary | `#F2F4F5` |
| Text secondary | `#9AA4AE` |
| Text tertiary | `#C9D1D9` |
| Accent | `#45D6F5` (text on accent: `#0B0D10`) |
| Danger | `#FF8A7A` |
| Font | Space Grotesk 400, 500, 600, 700 for everything |
| Corner radius | 0 everywhere. No rounded corners, including toggles and avatars |

Dark theme only. Eyebrow labels are 13sp, weight 600, uppercase, letter spacing 0.14em. Titles 36–44sp weight 700. Body 15–16sp. Primary actions are 64–88dp tall so they are easy to hit without looking closely; nothing interactive is under 44dp.

### 10.2 Screen list

1. **Setup.** Title "Set up Friday". One row per Setup row in section 9, plus the keys, each with a status or an Allow/Add button, in this order: Microphone, Background service, Calls and texts, Notification access, Accessibility, Battery limits, Trusted headphones, Claude API key, Picovoice key (only when it is not supplied at build time). The rows scroll between a fixed header and a fixed footer. Progress bar ("2 of 9 done"). Primary button "Start listening" starts the service and opens Home. It is enabled once the rows Friday cannot work without are done: Microphone, Background service, Claude API key, Picovoice key. The rest can be finished later; a command that needs one gets the `permission_missing` answer from 5.5. The design shows the first five rows only.
2. **Home, standing by.** App name, "Headset connected" chip, large mic mark, "Standing by", headline "Say “Hey Friday”", one line of reassurance that nothing leaves the phone until the wake phrase. Button "Pause listening". Bottom nav: Home, Activity, Settings.
3. **Listening.** "Listening" chip, "Wake word heard", headline "Go ahead", live level bars, a card showing the transcript so far. Large "Cancel" button and the hint "or say Never mind".
4. **Confirm message.** "Reading it back" chip, headline "Send this?", a card with recipient, channel and message text. "Send" (88dp, accent, "or say Yes") and "Cancel" (72dp, "or say No"). Footer: "Nothing sends without your yes."
5. **Activity.** List of today's commands, newest last: time, status (Done, Sent, Cancelled), what was heard, what Friday did. Backed by the Room log.
6. **Settings.** Groups: Voice (wake phrase, where Friday talks back), Ask me before (Sending messages on, Making calls on, Music and maps off), Brain (AI model, API key, Memory). Danger button "Stop Friday completely" stops the service.
7. **Memory.** Back link to Settings. Entries grouped under People and Defaults, each with the spoken phrase, its meaning and a forget button. Hint "Say “Hey Friday, remember…” to add one by voice" and an "Add a memory" button.

### 10.3 Not yet designed, build in the same style

- **Setup:** the four rows missing from the design (Calls and texts, Notification access, Trusted headphones, Picovoice key) and the scrolling row list. "Trusted headphones" asks for Nearby devices first, then opens a picker of bonded Bluetooth devices.
- **Settings:** a "Lock screen" group with Trusted headphones (shows the chosen device), Unlock for tasks (toggle), Phone PIN (set, change, test unlock).
- **Home states:** Thinking ("Working on it"), Error ("Didn't catch that"), Paused, and "Unlock once to start Friday" after a reboot.

## 11. Storage

| Data | Where |
|---|---|
| Settings (toggles, model id, trusted headset address) | DataStore |
| Claude API key, Picovoice key, lock PIN | Encrypted with a Keystore key |
| Activity log | Room: id, timestamp, heard, did, status, input tokens, output tokens |
| Memory | `filesDir/memory.md` |

Exclude everything from Android backup (`allowBackup="false"`).

## 12. Build order

Each milestone must run on a real phone before the next starts.

1. **Skeleton.** Project, theme and tokens, the seven screens with fake data, navigation.
2. **Wake word.** Foreground service, Porcupine, state flow, Home and Listening screens live. Test with the screen off and the phone in a pocket.
3. **Speech and agent.** Speech capture, Claude client, agent loop, TTS. One tool: `media_control`. End to end: "Hey Friday, next track".
4. **Locked-safe tools.** Volume, calls, SMS, notification replies, confirmation gate, activity log.
5. **Memory.** File store, `remember` and `forget`, Memory screen, system prompt injection.
6. **Screen control.** Accessibility service, `ScreenDriver`, `send_whatsapp`, `navigate_to`, `play_music`, `open_app`, generic `read_screen`, `tap`, `type_text`.
7. **Lock screen.** Trusted headset selection, connection tracking, PIN storage, unlock and relock, lock on disconnect.
8. **Hardening.** Battery exemption, restart after process death, reboot state, error speech, timeouts.

### Acceptance checks

- Phone locked in a pocket, headset on: "Hey Friday, pause" pauses music within about 2 seconds of finishing the phrase.
- "Hey Friday, message Sam on WhatsApp I'm running ten minutes late" reads the message back, sends only after "yes", and the phone is locked again afterwards.
- The same command with the trusted headset disconnected answers "I can't do that with the phone locked" and the phone stays locked.
- Saying "no" or staying silent at a confirmation sends nothing, and Activity shows Cancelled.
- "Hey Friday, remember that my favourite playlist is called Night Run" adds a line to Memory, and the next "play my favourite playlist" uses it.
- Turning the headset off locks the phone.
- The PIN and API key never appear in Logcat, the activity log, the memory file or a request body.

## 13. Risks to test first

Check these on the target phone before building on top of them.

1. **Headset mic input.** Confirm that Porcupine and `SpeechRecognizer` both receive audio from the Bluetooth headset mic, with the screen off. If `SpeechRecognizer` will not take headset audio, capture audio yourself and send it to a speech API.
2. **Starting activities from the background.** Opening WhatsApp or Maps from a service is restricted on recent Android. An enabled accessibility service is expected to be exempt. Confirm it.
3. **PIN entry by accessibility.** Confirm the keypad nodes are visible and clickable on this manufacturer's lock screen.
4. **Service survival.** Confirm the listening service lasts a 2 hour session with the screen off on this manufacturer's battery manager.
5. **Round-trip latency.** Measure wake word to action. Target under 3 seconds for simple commands. If simple media commands are too slow, match them locally with a small phrase list and skip the API.

## 14. Working rules for the agent

- Minimum SDK 31 (Android 12). Target the current stable SDK.
- Verify library versions and API details against current documentation rather than assuming.
- No secrets in the repository. Keys come from the Setup screen or `local.properties`.
- Unit test the agent loop, tool registry, confirmation gate, memory store and the lock rule with fakes for every device controller.
- Keep each device controller behind an interface so it can be faked.
- Stop and ask before changing anything in section 2 or section 7.
