# Contributing to Visor

Visor is a personal project with one owner. These rules apply to every change, whether a person or an AI agent makes it. Build steps are in the [README](README.md), and the design brief is in [docs/Visor-Technical-Spec.md](docs/Visor-Technical-Spec.md).

## Before coding

1. Read the code and the spec sections the change touches, and work out everything it could affect: callers, interfaces and their fakes, tests, dependency wiring, the manifest and permissions, the Gradle config and resources.
2. Plan the change: which files change, the approach, and which tests to add.
3. Create the branch, then write the code.

Changes to spec section 2 (fixed decisions) or section 7 (lock screen and trusted headphones) need the owner's approval first.

## Pull requests

- **One task per PR.** If you spot an unrelated problem while working, note it and fix it in a later PR. Related small items in one area, for example several speech-to-text issues, can share a PR.
- **Branches are stacked.** The first PR branches from `main`. Each later PR branches from the previous PR's branch and targets that branch as its base. Branch names use a type prefix: `feat/`, `fix/`, `chore/`, `docs/`.
- **Lifecycle:** open the PR as a draft, add the description, then mark it ready for review. Once it's ready it never goes back to draft.
- **Automated review:** every push to a ready PR queues a new review, which posts its findings as PR comments. Editing the description doesn't queue a review.
- **Review rounds:**
  - Check each finding against the code before acting on it, and write your own fix for the ones that are real.
  - Push all fixes for a round as a single commit.
  - If a fix also changes the PR description, update the description before pushing.
  - Don't reply to findings in PR comments or in the description. The code change is the answer.
- **Done:** a PR is ready to merge when there are 0 open issues and 0 new findings. The owner merges.

## Commits

- Write the subject line in the imperative ("Add trusted headset picker"). Use the body to list what changed.
- Don't add AI attribution lines (`Co-Authored-By`, generated-by footers) to commits or PR descriptions.

## Code

- Kotlin official code style (`kotlin.code.style=official`).
- Keep comments to a minimum. A comment explains what the code does, never intent, history, or a reply to a review.
- Put each device controller behind an interface so tests can use a fake. Unit test the agent loop, tool registry, confirmation gate, memory store and lock rule.
- Add a library in the PR that first uses it, with its version in `gradle/libs.versions.toml`. Check versions and APIs against current documentation, and respect the pinned AGP, Gradle and Kotlin versions explained in `CLAUDE.md`.
- Never commit secrets. API keys and the Picovoice key come from the Setup screen or `local.properties`. The lock PIN never leaves the device's Keystore-encrypted storage.
- Visor is a general hands-free assistant. Keep code, copy and examples free of motorbike or rider framing.

## Changelog

Every PR adds a short entry under `[Unreleased]` in [CHANGELOG.md](CHANGELOG.md), in the matching section (Added, Changed, Fixed, Removed).
