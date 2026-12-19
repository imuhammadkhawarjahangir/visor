# Visor

Personal Android voice assistant. Say "Hey Friday", then a command. The full brief is in [docs/Visor-Technical-Spec.md](docs/Visor-Technical-Spec.md) and the screen designs are in [docs/Visor app screens.html](docs/Visor%20app%20screens.html).

To report a bug or contribute, see [CONTRIBUTING.md](CONTRIBUTING.md). Every pull request that changes the app is a release: it adds its version to [CHANGELOG.md](CHANGELOG.md), and merging it into `main` publishes it as a [GitHub release](https://github.com/imuhammadkhawarjahangir/visor/releases) with a signed APK.

## Project layout

```
app/src/main/java/ashborne/visor/
  ui/        Compose screens, theme, navigation
  service/   ListeningService, VisorAccessibilityService, VisorNotificationListener
  voice/     WakeWordEngine, SpeechCapture, Speaker
  agent/     AgentLoop, ClaudeClient, ToolRegistry, SystemPromptBuilder
  tools/     one file per tool, ToolExecutor, ConfirmationGate
  device/    MediaController, TelephonyController, IntentLauncher, ScreenDriver, LockController
  memory/    MemoryStore
  data/      Room database, DataStore settings, SecretStore
app/src/main/assets/   wake phrase keyword file
app/src/test/java/ashborne/visor/   unit tests
gradle/libs.versions.toml           dependency and plugin versions
```

## Build

Requirements: Android Studio with its bundled JDK, and Android SDK platform 37.2 (Gradle installs it when it's missing).

- Android Studio: open the project folder and run the `app` configuration.
- Command line: set `JAVA_HOME` to the JDK bundled with Android Studio, then run `./gradlew assembleDebug`. The APK is written to `app/build/outputs/apk/debug/`.

`local.properties` holds the SDK path and local keys. Android Studio creates it, and it is never committed.
