# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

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

## Architecture (spec sections 3 to 8)

One `:app` module, package `ashborne.visor`, with packages by responsibility (see the README). Libraries are added by the PR that first uses them. The planned stack is Hilt, coroutines and Flow, OkHttp with kotlinx.serialization, Room, DataStore, and Keystore-encrypted secrets.

The flow of one command: `ListeningService` (a foreground service of type microphone) runs the Porcupine wake phrase on the headset mic, then `SpeechCapture` turns speech into a transcript. `AgentLoop` sends that to the Claude Messages API with tool definitions, for at most 8 tool rounds. `ToolExecutor` runs each `tool_use` through the device controllers, and `TextToSpeech` speaks the final text. The service exposes its session state as a `StateFlow`, and the UI renders from it.

Safety rules are enforced in app code, never left to the model:
- `ConfirmationGate` reads back messages and calls and waits for a spoken yes before they happen (5.6). `tap` refuses send, pay, buy, delete and confirm buttons unless the command has already passed confirmation.
- Only `ToolExecutor` unlocks the phone, and only while the trusted headset, matched by hardware address, is connected. It relocks when the command finishes, and disconnecting the headset locks the phone (7).
- The PIN and the API keys never reach the memory file, the activity log, Logcat or any request body.

Every device controller sits behind an interface with a fake. Unit tests cover the agent loop, tool registry, confirmation gate, memory store and lock rule.

## Working rules

The owner's workflow for Claude in this repository. `CONTRIBUTING.md` is the general guide for outside contributors.

- **Before coding:** read the code and spec sections the task touches to find everything it could affect. Post the plan in chat, then create the branch, then code. Plan approval isn't required.
- **One task per PR.** Note unrelated problems you find and handle them in the next PR. Related items in one area can share a PR.
- **Stacked branches:** the first PR branches from `main`. Each later PR branches from the previous PR's branch and targets it as its base.
- **Branch names:** `<type>/<branch-name>`, where the name is short and in kebab-case. Where two prefixes are listed, use the first.
  - `fix/` (or `bugfix/`): normal bug fixes that follow the standard development and release cycle.
  - `ft/` (or `feature/`): new features or enhancements.
  - `hf/` (or `hotfix/`): critical, emergency production fixes that bypass the standard release cycle to patch live code directly.
  - `refactor/`: restructuring code without changing external behaviour or fixing a bug.
  - `docs/`: documentation changes only.
  - `chore/`: maintenance tasks, dependency updates and build configuration changes.
- **PR lifecycle:** open as a draft, add the description, then mark it ready for review. It never goes back to draft.
- **Automated review:** every push queues a new review, which posts as PR comments. Editing the description doesn't queue one.
- **Review rounds:**
  - Check each finding against the code before fixing it, and write the fix yourself.
  - Push all of a round's fixes as one commit. If the description needs a change, edit it before pushing.
  - Never reply to the review on GitHub. The code is the answer.
  - The PR is ready at 0 open issues and 0 new findings. The owner merges.
- No AI attribution in commit messages or PR descriptions.
- Keep comments to a minimum. A comment explains what the code does, never intent or history.
- Every PR adds an entry under `[Unreleased]` in `CHANGELOG.md`.
