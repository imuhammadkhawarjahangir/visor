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

1. Fork the repository and create a branch from `main` with a short, descriptive name and a type prefix, for example `fix/confirmation-timeout`.
2. Keep each pull request to one change. Unrelated fixes go in their own pull requests.
3. Follow the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html). The project uses `kotlin.code.style=official`.
4. Keep device-specific code (media, calls, accessibility, lock screen) behind interfaces so it can be replaced with fakes in unit tests, and add or update tests for the logic you change.
5. Add new library versions to `gradle/libs.versions.toml`. The Android Gradle Plugin, Gradle and Kotlin versions are pinned to a combination that is known to work together; see `CLAUDE.md` before changing them.
6. If your change reaches the app, make it a release in the same pull request: see [Releases and versions](#releases-and-versions).

## Commit messages

Write a short subject line in the imperative mood ("Add trusted headset picker"), then a blank line, then a body that explains what changed and why if it isn't obvious.

## Pull requests

Before opening a pull request, make sure this passes:

```bash
./gradlew assembleDebug lintDebug testDebugUnitTest
```

The "Build & test" check runs the same steps on every pull request, after checking its version and changelog (see [Releases and versions](#releases-and-versions)). It must pass before anything can be merged into `main`. It also uploads a debug APK you can install to try the change.

In the pull request description, explain what the change does and why, link the related issue, and say how you tested it (including the phone and Android version if you ran it on a device). The owner reviews every pull request and may ask for changes before merging.

## Releases and versions

[CHANGELOG.md](CHANGELOG.md) records what each release changed, newest first. The version, X.Y.Z, is `visor.versionName` in `gradle.properties`. The build derives the Android version code from it (major × 1,000,000 + minor × 1,000 + patch), so each part stays below 1000.

**Every pull request that changes the app is a release.** It carries its own version and its own section of the changelog, and merging it into `main` publishes it as a GitHub release with a signed APK. A pull request that changes only docs, tests or CI ships nothing: no section and no version. Only these changes don't count as changing the app:

- anything in `docs/` or `.github/`;
- Markdown files in the repository root;
- unit and instrumented tests (`app/src/test/`, `app/src/androidTest/`);
- `.gitignore` and `.gitattributes`;
- the `visor.versionName` line itself.

A file moved or renamed counts at both its old and its new path, so moving app code into the tests still counts as changing the app.

**What a bump means**, from the side of whoever installs the update:

| Bump | When |
|---|---|
| Major | Updating needs more than installing the new APK over the old one: uninstalling first, setting something up again, or losing saved data. |
| Minor | New behaviour: a feature, a new voice command or tool, a new setting. |
| Patch | Fixes only, including speed and battery improvements. |

**Making the release**, in the pull request, as part of its change:

1. Set `visor.versionName` in `gradle.properties` to the current version, bumped as above.
2. In `CHANGELOG.md`, add a section for it right below `## Unreleased`, headed `## X.Y.Z - YYYY-MM-DD` with today's date. Write at least one entry, as a `- ` bullet, under `### Added`, `### Changed`, `### Fixed` or `### Removed`, for whoever installs it. An entry that needs anything beyond installing the APK says so.
3. Commit both with the change. Later pushes to the same pull request edit its section in place.

You can draft entries under `## Unreleased` while you work, but move them into your version's section before the pull request is merged. The "Build & test" check fails in three cases:

- `## Unreleased` has entries;
- a pull request that changes the app doesn't raise the version, or doesn't add exactly one section for it with at least one entry;
- a pull request that doesn't change the app raises the version or adds a section.

**When another pull request takes the number first** (two open at once, both 0.4.0, and the other merges), merge `main` into your branch, keep `main`'s version and sections, and give yours the next number. Stacked pull requests take numbers in their merge order, each above the one it's based on.

**Publishing** happens when a pull request merges into `main`:

- The release workflow publishes every version in the changelog that has no GitHub release yet, as "Visor vX.Y.Z" with its section as the notes.
- The newest version also gets `visor-vX.Y.Z.apk`, built and signed from the merged commit.
- If the run fails, run it again from the Actions tab, and it publishes whatever is missing.
- If nobody does that before the next release, the next run also publishes the missed version. It's tagged on the commit where that version was merged into `main`, and it has no APK of its own, since the newer APK includes its changes.
- A published release isn't changed afterwards: correcting a section's text in `CHANGELOG.md` doesn't edit its GitHub release notes.
