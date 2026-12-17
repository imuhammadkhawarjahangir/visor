# Contributing to Visor

Thanks for your interest in Visor. It's a personal Android voice assistant built around one owner's phone and headset, so its scope is deliberately narrow. Bug reports and ideas are welcome. Before starting a larger change, please open an issue to discuss it, so your time isn't spent on something that doesn't fit the project.

## Reporting bugs

Open an issue and include:

- your phone model and Android version, and the Visor version (shown on Visor's app info page in Android Settings);
- the steps to reproduce, what you expected, and what happened instead;
- relevant Logcat output, if you have it.

**Never paste API keys, the Picovoice access key, your phone PIN or personal messages** into an issue, a log or a screenshot.

## Suggesting features

Open an issue that describes the problem you want solved, not only the solution. The design brief in [docs/Visor-Technical-Spec.md](docs/Visor-Technical-Spec.md) lists what's in and out of scope. Changes to its fixed decisions (section 2) or to the lock-screen rules (section 7) need the owner's agreement before any code is written.

## Development setup

Build and run instructions are in the [README](README.md). Keys belong in `local.properties` or are entered in the app's Setup screen. Never commit them.

## Making changes

1. Fork the repository and create a branch from `main` with a short, descriptive name and a type prefix, for example `fix/confirmation-timeout`. The prefix sets the release version: `ft/` or `feature/` gives a new minor version, and every other prefix (`fix/`, `hf/`, `refactor/`, `docs/`, `chore/`) gives a patch version.
2. Keep each pull request to one change. Unrelated fixes go in their own pull requests.
3. Follow the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html). The project uses `kotlin.code.style=official`.
4. Keep device-specific code (media, calls, accessibility, lock screen) behind interfaces so it can be replaced with fakes in unit tests, and add or update tests for the logic you change.
5. Add new library versions to `gradle/libs.versions.toml`. The Android Gradle Plugin, Gradle and Kotlin versions are pinned to a combination that is known to work together; see `CLAUDE.md` before changing them.
6. Don't edit [CHANGELOG.md](CHANGELOG.md). Instead, add a `## Changelog` section to your pull request description, with a bullet list of the user-visible changes. You can group the bullets under `### Added`, `### Changed` or `### Fixed`. When the pull request is merged into `main`, a release is published and the bullets are added to the changelog.

## Commit messages

Write a short subject line in the imperative mood ("Add trusted headset picker"), then a blank line, then a body that explains what changed and why if it isn't obvious.

## Pull requests

Before opening a pull request, make sure this passes:

```bash
./gradlew assembleDebug lintDebug testDebugUnitTest
```

The "Build & test" check runs the same steps on every pull request, and it must pass before anything can be merged into `main`. It also uploads a debug APK you can install to try the change.

In the pull request description, explain what the change does and why, link the related issue, say how you tested it (including the phone and Android version if you ran it on a device), and include the `## Changelog` section. The owner reviews every pull request and may ask for changes before merging.
