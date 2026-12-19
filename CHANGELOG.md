# Changelog

What changed in each Visor release. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html) as the contributing guide's ["Releases and versions"](CONTRIBUTING.md#releases-and-versions) reads it for Visor.

Every pull request that changes the app is a release. In the pull request, it adds its own section here and sets the same version as `visor.versionName` in `gradle.properties`. When it's merged into `main`, the release workflow publishes that section as a GitHub release with the signed APK. A pull request that changes only docs, tests or CI has no section and no version.

## Unreleased

## 0.3.0 - 2026-12-17

### Added

- The app's screens: setup, home, listening, confirm, activity, settings and memory, in the Visor design with Space Grotesk.
- Navigation between Home, Activity and Settings, with Memory reached from Settings.
- A demo command on the Home screen that walks through listening, confirming and sending, until the real voice service arrives.

## 0.2.0 - 2026-12-17

### Added

- Launcher icon: the Visor mark, a cyan visor with five voice-level bars, on the dark background. Android 13 and later can show it as a themed icon.

## 0.1.1 - 2026-12-17

### Changed

- The Build & Test check runs on pull requests only. Merges into `main` are linted, tested and built by the release workflow, which also keeps the Gradle cache fresh.
- A failed release build uploads its lint and test reports, and each release run announces the version it picks.

## 0.1.0 - 2026-12-17

This first release also covers #1 (Set up Android project structure), whose own release didn't run.

### Added

- Android project setup: Gradle 9.8.1, Android Gradle Plugin 9.4.1, Kotlin 2.5.0 and Compose, with the package layout from the spec and a minimal launcher screen.
- Android backup disabled for all app data, including device-to-device transfer.
- Build & Test checks for pull requests, and a signed GitHub release for every pull request merged into `main`.
- README, contributing guide, CLAUDE.md and changelog.

### Fixed

- Releases start again: the release workflow runs on pushes to `main`, because GitHub now blocks `pull_request_target` on public repositories.
