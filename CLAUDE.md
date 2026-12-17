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

A signed release build needs the release keystore. Set `VISOR_KEYSTORE_FILE`, `VISOR_KEYSTORE_PASSWORD`, `VISOR_KEY_ALIAS` and `VISOR_KEY_PASSWORD`, then run `./gradlew assembleRelease -Pvisor.versionName=X.Y.Z -Pvisor.versionCode=N`. Without those variables the release APK is unsigned, and local builds default to version `0.0.0-dev`.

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

- **`main` is protected** by the "Protect main" repository ruleset: changes need a pull request, the "Build & test" check must pass, and force-pushes and deletion are blocked. Only deploy keys can bypass it, and the only deploy key belongs to the release workflow.
- **`.github/workflows/build.yml`** runs lint, unit tests and a debug build on pull requests only, and a newer push to a pull request cancels its older run. Its job, "Build & test", is the required check. It uploads the debug APK as an artifact. Pushes to `main` don't run it: `release.yml` lints, tests and builds the merge commit. `setup-gradle` only saves the Gradle cache from `main`, so the release job is what keeps that cache fresh; pull request runs only restore it.
- **`.github/workflows/release.yml`** runs on every push to `main`. It releases only when the pushed commit is a pull request's merge commit, which it looks up through the GitHub API (`commits/{sha}/pulls`, matching `merge_commit_sha`). The workflow's own changelog commit (committer `github-actions[bot]`, subject "Update changelog for v…") releases nothing. For any other push the lookup is retried for about a minute, and if no pull request turns up the run fails, so a merge is never skipped without anyone noticing. Use "Re-run failed jobs" once GitHub has linked the commit. A run also fails if an earlier merge since the latest tag still has no release, or if the latest tag isn't an ancestor of the commit being released, so versions always follow merge order. Re-run the earlier failed runs first, then the blocked one. Until the first tag exists, the check counts from `RELEASE_BASELINE` in `release.yml` (4f3e7d9, the last commit before releases worked). Merges into other branches don't release. Release runs queue one after another (`queue: max`), so merges made close together each get their own release. The steps:
  1. The `prepare` job picks the next version from the latest `vX.Y.Z` tag. The first release is 0.1.0; an `ft/` or `feature/` branch raises the minor version, and any other branch raises the patch. versionCode is major × 1,000,000 + minor × 1,000 + patch. For a new major version, push the tag (for example `v1.0.0`) by hand, and later releases count from it.
  2. Run lint and the unit tests, and build a signed APK, from the merge commit.
  3. `gh release create --target <merge commit>` creates the tag and publishes "Visor vX.Y.Z" with `visor-vX.Y.Z.apk` attached.
  4. Add the version's section to `CHANGELOG.md` and push that commit to `main` with the deploy key.

  Every step can be re-run safely:
  - `prepare` reuses the version of a `vX.Y.Z` tag that already points at the merge commit.
  - An existing release gets its APK re-uploaded.
  - A changelog section that's already there is left alone.
  - A tag that points at a different commit stops the run with an error.

  After a failure, use "Re-run failed jobs". A failed build uploads its lint and test reports as `reports-<sha>`.

  If a merge commit can never pass the build (for example, two pull requests that each passed alone fail lint together), re-running won't help, and the merge-order check blocks every later release. Fix it in a new pull request, and mention the broken one in its changelog. Then tag the broken merge commit by hand with the version its failed run announced (`git tag vX.Y.Z <sha>`, then `git push origin vX.Y.Z`). That version gets no release, and the fix releases the next one. If the fix merged before the tag was pushed, re-run the fix's failed Release run.
- **Release notes** come from a `## Changelog` section in the pull request description (bullets, optionally grouped under `### Added`, `### Changed` or `### Fixed`), and fall back to the PR title. Without headings, the category follows the branch type. Pull requests never edit `CHANGELOG.md`.
- **Repository secrets:** `VISOR_KEYSTORE_BASE64`, `VISOR_KEYSTORE_PASSWORD`, `VISOR_KEY_ALIAS` and `VISOR_KEY_PASSWORD` hold the release signing key; `VISOR_DEPLOY_KEY` holds the deploy key's private half.
- `release.yml` runs with secrets, so it builds only commits already on `main`. Read pull request titles, descriptions and branch names from the API's JSON inside scripts, never inline them in `run:`. Don't switch it to `pull_request_target`: GitHub blocks that trigger by default on public repositories (enforced since 2 December 2026).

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
