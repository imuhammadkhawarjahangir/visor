# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Start of every session and after every compaction

Do these first, before any other work:

1. **Read every file in this project's memory folder**, not only `MEMORY.md`. The memory files hold the owner's working rules and the current status of work: open PR, branch, review round, backlog and next task.
2. **Load the available plugins, skills, tools and MCP servers.** Go through the skills list and the deferred tools, and load the schemas the work is likely to need. For code, use Serena: call `initial_instructions` to get its session id, and check that it reports `kotlin` as an active language server.

## Project

Visor is a personal, sideloaded Android voice assistant for one user. You say "Hey Friday" and a command. Claude, using tool calling, works out the action, and the app carries it out with the phone locked in a pocket. The source of truth is `docs/Visor-Technical-Spec.md`: read the sections that touch your task before writing code. Spec section 2 (fixed decisions) and section 7 (lock screen and trusted headphones) must not change without asking the owner.

Visor is a general hands-free assistant. Don't add motorbike or rider framing to code, copy or docs.

`docs/Visor app screens.html` (the seven screen designs) and `docs/Visor logo.html` are self-unpacking bundles. Their markup is stored gzip-compressed and base64-encoded in the `__bundler/manifest` script, and each screen is itself a nested bundle. To read or change the text, decode those entries; don't edit the HTML directly.

## Commands

Terminal builds need Android Studio's bundled JDK. `gradle/gradle-daemon-jvm.properties` pins the Gradle daemon to JDK 25.

```bash
export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"   # Git Bash
./gradlew assembleDebug                      # APK in app/build/outputs/apk/debug/
./gradlew lintDebug                          # report in app/build/reports/lint-results-debug.html
./gradlew testDebugUnitTest                  # all unit tests
./gradlew testDebugUnitTest --tests "ashborne.visor.<package>.<TestClass>"              # one class
./gradlew testDebugUnitTest --tests "ashborne.visor.<package>.<TestClass>.<testName>"   # one test
```

A signed release build needs the release keystore. Set `VISOR_KEYSTORE_FILE`, `VISOR_KEYSTORE_PASSWORD`, `VISOR_KEY_ALIAS` and `VISOR_KEY_PASSWORD`, then run `./gradlew assembleRelease`. Without those variables the release APK is unsigned. Every build takes its version from `visor.versionName` in `gradle.properties`, and derives the version code from it.

`adb` isn't on PATH: use `$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe`. Install and launch on the test phone:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n ashborne.visor/.MainActivity
```

## Build setup (pinned on purpose)

- AGP 9.4.1, Gradle 9.8.1 and Kotlin 2.5.0 are pinned together: Kotlin 2.5.0 fully supports AGP only up to 9.4.1 and Gradle only up to 9.8.1. Don't raise AGP or Gradle until Kotlin's compatibility table covers the new versions. Lint's `AndroidGradlePluginVersion` warnings about newer versions are expected.
- AGP 9 has built-in Kotlin. Never apply `org.jetbrains.kotlin.android`: it fails the build. The Kotlin version comes from the Compose compiler plugin declared in the root `build.gradle.kts`.
- compileSdk is 37.2 (`release(37) { minorApiLevel = 2 }`) because Compose 1.13 requires 37.1 or later. targetSdk is 37 and minSdk is 31.
- The test phone runs Android 12 (API 31). Treat Android 12 behaviour as the baseline: it has no `POST_NOTIFICATIONS` runtime permission and no "restricted settings" block for sideloaded apps.
- All versions live in `gradle/libs.versions.toml`. The configuration cache is on.
- The JDK version is set in two places that must agree: `.github/.java-version` for CI, and `gradle/gradle-daemon-jvm.properties` for the local Gradle daemon. Both are 25.

## CI and releases

- **`main` is protected** by the "Protect main" repository ruleset: changes need a pull request, the "Build & test" check must pass, and force-pushes and deletion are blocked. No workflow pushes to `main` and none uses a deploy key, so the ruleset needs no bypass: keep its bypass list empty.
- **`.github/workflows/build.yml`** runs on pull requests only, and a newer push to a pull request cancels its older run. Its job, "Build & test", is the required check.
  - It first checks the version and changelog against the pull request's base branch (see below).
  - Then it runs lint, the unit tests and a debug build, and uploads the debug APK as an artifact.
  - Pushes to `main` don't run it: `release.yml` lints, tests and builds each new version.
  - `setup-gradle` only saves the Gradle cache from `main`, so release builds keep that cache fresh; pull request runs only restore it.
- **Versions and changelog** (CONTRIBUTING.md, "Releases and versions"): every pull request that changes the app is a release, and carries its own version and changelog section.
  - **Making it:** set `visor.versionName` in `gradle.properties`, and add `## X.Y.Z - YYYY-MM-DD` right below `## Unreleased` in `CHANGELOG.md`, with at least one `- ` entry under `### Added`, `### Changed`, `### Fixed` or `### Removed`. The build derives versionCode as major × 1,000,000 + minor × 1,000 + patch.
  - **Bumps:** major when updating needs more than installing the APK over the old one, minor for new behaviour, patch for fixes only.
  - **No release** for a pull request that changes only `docs/`, `.github/`, root Markdown files, `app/src/test/`, `app/src/androidTest/`, `.gitignore`, `.gitattributes` or the version line itself: it has no version and no section. A moved or renamed file counts at both its old and new path.
  - **Stacked pull requests** take numbers in merge order, each above its base.
  - `## Unreleased` must be empty when a pull request merges.
- **`.github/workflows/release.yml`** runs on pushes to `main` that change `CHANGELOG.md`, `gradle.properties` or the workflow.
  - It publishes every changelog version that has no GitHub release yet, oldest first, as "Visor vX.Y.Z", with its section as the notes and tagged on the pushed commit.
  - The current version (`visor.versionName`, which must be the newest section) gets `visor-vX.Y.Z.apk`, built after lint and the unit tests and signed, and is marked latest.
  - An older version with no release (its run failed and nobody re-ran it) is published without an APK, tagged on the `main` commit where its version was merged, and its notes point to the newer APK.
  - It never commits. Release runs queue one after another (`queue: max`).
  - Re-running is safe: published releases are left alone (editing a published section doesn't change its notes), and a missing APK is uploaded. After a failure, use "Re-run failed jobs". A failed build uploads its lint and test reports as `reports-<sha>`.
- **Repository secrets:** `VISOR_KEYSTORE_BASE64`, `VISOR_KEYSTORE_PASSWORD`, `VISOR_KEY_ALIAS` and `VISOR_KEY_PASSWORD` hold the release signing key.
- `release.yml` runs with secrets, so it builds only commits already on `main`. Don't switch it to `pull_request_target`: GitHub blocks that trigger by default on public repositories (enforced since 2 December 2026).

## Architecture (spec sections 3 to 8)

One `:app` module, package `ashborne.visor`, with packages by responsibility (see the README). Set up so far: Compose, Navigation 3 and kotlinx.serialization. Still to come: Hilt, OkHttp, Room, DataStore and Keystore-encrypted secrets.

The UI (milestone 1) is built on foundation-only Compose, without Material:
- `ui/theme` holds the spec's design tokens (`VisorColors`, `VisorType`, and Space Grotesk as a variable font).
- `ui/components` holds the square-cornered building blocks.
- `ui/screens` holds the stateless screens. Each takes plain state and callbacks, and has `@VisorPreview`s.
- `ui/navigation/VisorApp` owns a Navigation 3 back stack of `@Serializable` `NavKey`s. The back-stack rules are plain functions in `Destinations.kt`, unit-tested in `BackStackTest`. Listening and Confirm aren't back-stack entries: they are drawn in place of `NavDisplay` from the session state.
- For now all state comes from `ui/fake/FakeAppState`, a demo `ViewModel` in which tapping the Home mic simulates "Hey Friday". The service replaces it in milestone 2.
- `MainActivity` is portrait-only, per spec section 10.
- Insets: the root pads by `safeDrawing` plus the bottom mandatory-gesture inset. Some devices, such as the OnePlus test phone in gesture mode, report a 0 px navigation bar while reserving a 90 px home-swipe zone.

The flow of one command: `ListeningService` (a foreground service of type microphone) runs the Porcupine wake phrase on the headset mic, then `SpeechCapture` turns speech into a transcript. `AgentLoop` sends that to the Claude Messages API with tool definitions, for at most 8 tool rounds. `ToolExecutor` runs each `tool_use` through the device controllers, and `TextToSpeech` speaks the final text. The service exposes its session state as a `StateFlow`, and the UI renders from it.

Safety rules are enforced in app code, never left to the model:
- `ConfirmationGate` reads back messages and calls and waits for a spoken yes before they happen (5.6). `tap` refuses send, pay, buy, delete and confirm buttons unless the command has already passed confirmation.
- Only `ToolExecutor` unlocks the phone, and only while the trusted headset, matched by hardware address, is connected. It relocks when the command finishes, and disconnecting the headset locks the phone (7).
- The PIN and the API keys never reach the memory file, the activity log, Logcat or any request body.

Every device controller sits behind an interface with a fake. Unit tests cover the agent loop, tool registry, confirmation gate, memory store and lock rule.

## Branch names

`<type>/<branch-name>`, where the name is short and in kebab-case. Where two prefixes are listed, use the first.

- `fix/` (or `bugfix/`): normal bug fixes that follow the standard development and release cycle.
- `ft/` (or `feature/`): new features or enhancements.
- `hf/` (or `hotfix/`): critical, emergency production fixes that bypass the standard release cycle to patch live code directly.
- `refactor/`: restructuring code without changing external behaviour or fixing a bug.
- `docs/`: documentation changes only.
- `chore/`: maintenance tasks, dependency updates and build configuration changes.
