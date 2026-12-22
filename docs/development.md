# Development guide

How to test Picmorrow, what CI runs and how the repository is protected. To get the app running, start with the [README](../README.md#run-it).

Platform configuration: `compileSdk = 37.1`, `targetSdk = 36`, `minSdk = 30`, iOS 16.0 or later. Android Studio downloads the SDK on first sync.

## Tests and checks

| Goal | Command |
| --- | --- |
| ktlint, detekt, Android lint | `make lint` |
| Shared tests on the Android host + Android unit tests | `make test` |
| Shared tests on the iOS simulator + simulator app build (macOS) | `make ios` |
| Unit tests with a Jacoco report | `make coverage` |
| Check screenshots | `./gradlew verifyPaparazziDebug` |
| Record screenshots after a UI change | `./gradlew recordPaparazziDebug` |
| Compile the UI tests | `./gradlew :androidApp:compileDebugAndroidTestKotlin` |
| Lint, tests and coverage together | `make ci` |
| Regression suite (needs a running emulator) | `make regression` |

The `regression/` suite (pytest + Appium, one page object per screen) runs before a release with the unit tests and the Maestro journeys, and publishes one report. It checks the main journeys and the values read from fixed test photos. See [regression/README.md](../regression/README.md).

## CI

| Workflow | When | What |
| --- | --- | --- |
| `pr-quality-checks.yml` | every PR | lint and static analysis, unit tests with coverage, Paparazzi snapshots and emulator UI tests (Ubuntu); iOS simulator tests and an `iosApp` build (macOS). Only the platform a PR touches runs |
| `pr-rules.yml` | every PR | Conventional Commit title with a lowercase subject, description of at least 20 characters |
| `regression.yml` | PRs with the `regression` label, or manual | unit tests, Maestro journeys and the Appium suite, with a report |
| `pages.yml` | push to `main`, after Regression | GitHub Pages: `docs/` (privacy policy) and the latest regression report under `/regression/` |
| `maestro.yml` | push to `main`, nightly, manual, and PRs that change the flows | Maestro end-to-end flows in `.maestro/` |
| `nightly.yml` | nightly | full CI check |
| `build-apk-main.yml` | push to `main` | signed Android App Bundle |
| `firebase-qa.yml` | push, manual | Firebase App Distribution and Test Lab |
| `deploy.yml` | manual, or the releases dashboard | release branch, notes, regression and the Play upload |
| `play-release.yml` | `v*` tag, manual | signed bundle uploaded to a Play track |
| `codeql.yml`, `gitleaks.yml`, `mobsf.yml` | PRs, plus push or schedule | code scanning, secret scanning and a MobSF security scan |
| `delete-merged-branch.yml` | PR merged | deletes the merged branch, but keeps `release/*` branches for patch releases |

Signed release builds need these repository secrets: `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD`. Play Release also needs `FIREBASE_CONFIG_RELEASE` and `PLAY_SERVICE_ACCOUNT_JSON`.

## Releasing

Releases are cut from `main` with **Actions > Deploy to Google Play** or the buttons on the [releases dashboard](https://shyakdas.github.io/releases/). Nothing is uploaded unless Regression passes, and production waits for the owner's approval. The steps are in [releasing.md](releasing.md).

The store listing text lives in `fastlane/metadata/android/en-US/`: the Play title is `Picmorrow: Photo Task Reminder` and the launcher label is `Picmorrow`. See also the [Play release checklist](play-store-release-checklist.md).

## Repository rules

- Only the owner has write access. Contributions come in as pull requests from forks.
- Workflows on pull requests from outside contributors wait for the owner's approval before they run.
- A ruleset blocks deleting or force-pushing `main` and `release/*`.
- The `production` environment needs the owner's approval, and it only deploys from `main`.
- The Play service account can upload to testing tracks only, not production.

Checks every pull request should pass before merging:

- `Validate PR title & description`
- `Lint & Static Analysis`
- `Unit Tests & Coverage`
- `Snapshot Tests`
- `iOS Build & Tests`
