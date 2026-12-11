<!-- Copyright (c) 2026 shyakdas -->

<p align="center">
  <img src="docs/images/store/feature-graphic.png" alt="Picmorrow: Point. Snap. Done. On-device AI, photos stay on your phone." width="100%">
</p>

# Picmorrow

[![PR Checks](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/pr-quality-checks.yml/badge.svg)](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions)
[![Nightly Build](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/nightly.yml/badge.svg)](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions)
[![Dependabot](https://img.shields.io/badge/dependabot-enabled-brightgreen)](https://github.com/shyakdas/Picmorrow-Photo-Tasks/security/dependabot)
[![Coverage](https://codecov.io/gh/shyakdas/Picmorrow-Photo-Tasks/branch/main/graph/badge.svg)](https://codecov.io/gh/shyakdas/Picmorrow-Photo-Tasks)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

[![On-device AI](https://img.shields.io/badge/%E2%9C%A6%20AI-on--device-E8654A)](#on-device-ai)
[![ML Kit](https://img.shields.io/badge/Android-ML%20Kit%20text%20recognition-4285F4?logo=google&logoColor=white)](https://developers.google.com/ml-kit/vision/text-recognition/v2/android)
[![Apple Vision](https://img.shields.io/badge/iOS-Apple%20Vision-000000?logo=apple&logoColor=white)](https://developer.apple.com/documentation/vision/recognizing-text-in-images)
[![Private](https://img.shields.io/badge/photos-never%20leave%20your%20phone-2E7D32)](#on-device-ai)

**Point. Snap. Done.**

Picmorrow turns a photo into a task in seconds. Snap where you parked, a bill to pay, a shopping
list or a parcel to collect, and Picmorrow reads the text in the photo and fills in the task for
you. Add a reminder and get on with your day.

It is an open-source Android and iOS app built with Kotlin Multiplatform and Compose
Multiplatform. Version 1.1.0 is in closed testing on Google Play.

- Brand name: `Picmorrow`
- Play Store title: `Picmorrow: Photo Task Reminder`
- Launcher label: `Picmorrow`

## Demo

<p align="center">
  <a href="https://www.youtube.com/watch?v=D0iQwIuJKoU">
    <img src="https://img.youtube.com/vi/D0iQwIuJKoU/hqdefault.jpg" alt="Watch the 30-second Picmorrow demo on YouTube" width="480">
  </a>
</p>

<p align="center"><a href="https://www.youtube.com/watch?v=D0iQwIuJKoU">Watch the 30-second demo on YouTube</a></p>

## Screenshots

<table>
  <tr>
    <td><img src="docs/images/store/01-point-snap-done.png" alt="Point. Snap. Done. Turn any photo into a task in seconds" width="220"></td>
    <td><img src="docs/images/store/02-snap-anything.png" alt="Snap anything you need to remember" width="220"></td>
    <td><img src="docs/images/store/03-ai-fills-it-in.png" alt="AI fills in the task for you" width="220"></td>
    <td><img src="docs/images/store/04-reminders.png" alt="A nudge at the right time" width="220"></td>
  </tr>
  <tr>
    <td><img src="docs/images/store/05-photo-kept.png" alt="Your photo, right where you need it" width="220"></td>
    <td><img src="docs/images/store/06-clear-it.png" alt="Clear it when you're done" width="220"></td>
    <td><img src="docs/images/store/07-private.png" alt="No account. No ads. Your photos stay on your phone" width="220"></td>
    <td></td>
  </tr>
</table>

These are the Play Store screenshots. They are built from the app's own Paparazzi snapshots
(`androidApp/src/test/snapshots/images/`), with sample photos drawn into the photo slots.

## How it works

1. **Point** your camera at anything you need to remember.
2. **Snap.** Picmorrow reads the photo on your phone and types the title, notes and category for you.
3. **Done.** Pick a reminder time, or just keep it in your list. Tick it off when it's done.

## Features

- Capture a photo and turn it into a task with a category (Parking, Buy, Collect), title and notes
- **On-device AI** fills in the task from the photo: its text (English, Hindi, Marathi or Nepali) is read on the device, shown with a scan animation, and typed into the title, notes and category; a photo with no text gets a title from what it shows ([how it works](#on-device-ai))
- Deadlines in the photo ("Expires 14:30", "Collect by 8 Dec") become a one-tap reminder suggestion
- A parking level and bay read from the photo ("B2", "C14") stays on the task as a badge
- Optional reminders: quick presets or a custom date and time, delivered as a notification that opens the task
- Active and Completed lists with category filters
- Complete a task and optionally save its photo to the device gallery
- Light, dark or system theme, and text that grows with your font size
- Layouts that adapt to tablets and foldables
- A home screen widget that shows your next reminder ([details](docs/home-screen-widget.md))
- Share a task as a picture card
- Links to Picmorrow open straight in the app ([web links](docs/web-links/README.md))
- Optional notifications for update news, and an in-app banner for outages or news ([push](docs/push-notifications.md), [banner](docs/announcement-banner.md))
- Android only: a home-screen shortcut that opens the camera directly

**Private by design.** No account and no ads. Photos and tasks stay on your phone. Anonymous usage
statistics and crash reports help improve the app, and both can be turned off in Settings. See
the [privacy policy](docs/privacy-policy.html).

## On-device AI

Picmorrow reads the photo you take and fills in the task for you, right on your phone. No
photo is uploaded, no API key is needed, and it works offline and costs nothing to run.

| What you see | What runs |
| --- | --- |
| Title, notes and category typed in from the photo | Text recognition on the device, then `SuggestTaskUseCase` ranks the lines |
| A title for a photo with no text (a plant, a tap, a jacket) | Image labeling on the device, then `SuggestTaskFromLabelsUseCase` picks the most specific confident label |
| Hindi, Marathi and Nepali labels and signs read too | ML Kit's Devanagari recognizer alongside the Latin one, merged by `mergeDevanagariLines`; Hindi clue words in `SuggestTaskUseCase` |
| "Remind me ..." suggestion from a deadline or expiry | `FindDeadlineUseCase` parses dates and times in the text read |
| Parking level and bay kept as a badge | `SuggestTaskUseCase` picks the level and bay out of the text read into a `ParkingSpot` |

| Platform | Engine |
| --- | --- |
| Android | [ML Kit text recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android), bundled Latin and Devanagari models (`MlKitPhotoTextReader`); [ML Kit image labeling](https://developers.google.com/ml-kit/vision/image-labeling/android), bundled model (`MlKitPhotoLabeler`) |
| iOS | [Apple Vision](https://developer.apple.com/documentation/vision/recognizing-text-in-images) `VNRecognizeTextRequest`, accurate level, adding Hindi, Marathi or Nepali when the iOS version supports them (`VisionPhotoTextReader`); Vision `VNClassifyImageRequest` (`VisionPhotoLabeler`) |

Both sit behind shared `PhotoTextReader` and `PhotoLabeler` interfaces, so the task logic is plain Kotlin in
`commonMain` and is tested once for both platforms. This is on-device machine learning, not a
chat model: there is no LLM in the app today. In the app, the **✦ AI** badge on the home screen
opens a short "AI is on" sheet that explains the same thing.

## Tech Stack

- Kotlin Multiplatform (Android + iOS), Kotlin 2.5
- Compose Multiplatform 1.13 + Material 3, Compose resources
- JetBrains Navigation Compose and lifecycle ViewModel
- Room (KMP) and DataStore for local storage
- Koin for dependency injection
- kotlinx-coroutines, kotlinx-datetime, Kermit logging
- Android: CameraX, AlarmManager, MediaStore, ML Kit text recognition and image labeling (on-device)
- iOS: AVFoundation, UserNotifications, Photos, Vision (on-device), SwiftUI host app
- ktlint
- detekt
- Jacoco
- Paparazzi
- GitHub Actions

Platform configuration:
- Android: `compileSdk = 37.1`, `targetSdk = 36`, `minSdk = 30`
- iOS: 16.0 or later

## Architecture

MVVM with Clean Architecture and a feature-first layout. Nearly all code is shared:

```text
androidApp/        Android app shell
  src/main/        MainActivity, PicmorrowApplication, Koin AppModule,
                   AlarmManager reminders, MediaStore gallery export, launcher icon and splash
shared/            Kotlin Multiplatform module
  src/commonMain/  domain, Room database, DataStore, repositories, ViewModels,
                   Compose screens, navigation, theme, Compose resources (strings, images)
  src/androidMain/ CameraX preview, Android permissions and intents, date formatting
  src/iosMain/     AVFoundation camera, local-notification reminders, photo library export
  src/commonTest/  shared tests (run on Android host and the iOS simulator)
  schemas/         exported Room schemas
iosApp/            Xcode project (SwiftUI shell that hosts the shared Compose UI)
```

Each feature in `shared` (onboarding, home, completed, camera, phototasks, taskdetails, settings)
is split into:
- `presentation`: Compose UI, route wiring, ViewModels, UI state
- `domain`: use cases and feature models (pure Kotlin)
- `data`: repositories, local persistence, integrations
- `platform`: interfaces with Android and iOS implementations, where the OS differs

See [docs/architecture.md](docs/architecture.md) for package structure, dependency rules,
navigation and persistence, and [docs/kmp-migration-plan.md](docs/kmp-migration-plan.md) for how
the app moved from Android-only to Kotlin Multiplatform.

## Setup

### Requirements

- Android Studio latest stable
- JDK 21 for CI parity
- Android SDK 37.1 (Android Studio downloads it on first sync)
- For iOS: macOS with Xcode 26 or later

### Clone

```bash
git clone https://github.com/shyakdas/Picmorrow-Photo-Tasks.git
cd Picmorrow-Photo-Tasks
```

You don't need any Firebase or signing files to build and test. The `google-services.json` files
are kept out of the repo, and without them the build writes a placeholder that sends nothing
anywhere, so a fresh clone or a fork builds, lints and runs its tests as is.

### Open in Android Studio

1. Open the project folder
2. Sync Gradle
3. Select the `debug` variant for local work
4. Run the app on an emulator or device

### Run on iOS

1. Open `iosApp/iosApp.xcodeproj` in Xcode
2. To run on a device, set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`
3. Pick a simulator or device and press Run (the first build also compiles the shared Kotlin framework)

### Build from Terminal

```bash
./gradlew :androidApp:assembleDebug
make ios   # macOS only: shared tests on the iOS simulator + simulator app build
```

## Running Tests

### Static Analysis

```bash
./gradlew ktlintCheck detekt :androidApp:lintDebug
```

### Unit Tests

```bash
./gradlew :shared:testAndroidHostTest testDebugUnitTest
./gradlew :shared:iosSimulatorArm64Test   # macOS only
```

### UI Test Compilation

```bash
./gradlew :androidApp:compileDebugAndroidTestKotlin
```

### Screenshot Tests

Record snapshots:

```bash
./gradlew recordPaparazziDebug
```

Verify snapshots:

```bash
./gradlew verifyPaparazziDebug
```

### Coverage

```bash
./gradlew jacocoTestReport
```

### Make shortcuts

| Command | Runs |
| --- | --- |
| `make lint` | ktlint, detekt, Android lint |
| `make test` | shared tests on the Android host + Android unit tests |
| `make coverage` | Android unit tests + Jacoco report |
| `make ci` | lint + tests + coverage (what the Ubuntu CI jobs run, except snapshots) |
| `make ios` | macOS only: shared tests on the iOS simulator + simulator build of `iosApp` |

### Regression suite

Before a release, the `regression/` suite (pytest + Appium, one page object per screen) runs
together with the unit tests and the Maestro journeys, and publishes one report. It checks the
main journeys and the values read from fixed test photos (`regression/fixtures/cases.yaml`).

```bash
make regression   # needs a running emulator; see regression/README.md
```

## CI

GitHub Actions in this repository run:

| Workflow | When | What |
| --- | --- | --- |
| `pr-quality-checks.yml` | every PR | lint and static analysis, unit tests with coverage, Paparazzi snapshots and emulator UI tests (Ubuntu); iOS simulator tests and an `iosApp` build (macOS). Only the platform a PR touches runs |
| `pr-rules.yml` | every PR | Conventional Commit title with a lowercase subject, description of at least 20 characters |
| `regression.yml` | PRs with the `regression` label, or manual | unit tests, Maestro journeys and the Appium suite, with a report |
| `pages.yml` | push to `main`, after Regression | GitHub Pages: `docs/` (privacy policy) and the latest regression report under `/regression/` |
| `maestro.yml` | PRs, push, schedule | Maestro end-to-end flows in `.maestro/` |
| `nightly.yml` | nightly | full CI check |
| `build-apk-main.yml` | push to `main` | signed Android App Bundle |
| `firebase-qa.yml` | push, manual | Firebase App Distribution and Test Lab |
| `cut-release.yml` | manual | release branch, version, Play notes, release PR and regression; tags and ships after approval |
| `play-release.yml` | `v*` tag, manual | signed bundle uploaded to a Play track |
| `codeql.yml`, `gitleaks.yml`, `mobsf.yml` | PRs, plus push or schedule | code scanning, secret scanning and a MobSF security scan |
| `delete-merged-branch.yml` | PR merged | deletes the merged branch, but keeps `release/*` branches for patch releases |

Signed release builds require these repository secrets:
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

Play Release also needs `FIREBASE_CONFIG_RELEASE` and `PLAY_SERVICE_ACCOUNT_JSON`.

## Releasing

Releases are cut from `main` with **Actions > Cut Release**: it makes the `release/x.y` branch,
sets the version, drafts the Play "What's new" text from the merged PRs, opens the release PR and
runs the regression suite. Nothing is tagged or sent to Play until you approve the ship job. See
[docs/releasing.md](docs/releasing.md).

The store listing text lives in `fastlane/metadata/android/en-US/`, and the Play checklist in
[docs/play-store-release-checklist.md](docs/play-store-release-checklist.md).

## Repository Rules

How releases and branches are protected:
- Only the owner has write access. Contributions come in as pull requests from forks.
- Workflows on pull requests from outside contributors wait for the owner's approval before they run.
- A ruleset blocks deleting or force-pushing `main` and `release/*`.
- The `release` environment needs the owner's approval before anything is tagged or sent to Play,
  and it only deploys from `main`.
- The Play service account can upload to testing tracks only, not production.

Checks every pull request should pass before merging:
- `Validate PR title & description`
- `Lint & Static Analysis`
- `Unit Tests & Coverage`
- `Snapshot Tests`
- `iOS Build & Tests`

## Contributing

Contributions are welcome, but consistency matters. Found a bug or have an idea? Open an
[issue](https://github.com/shyakdas/Picmorrow-Photo-Tasks/issues/new/choose) with the bug report or
feature request template. Please report security problems privately, as [SECURITY.md](SECURITY.md)
describes, not in a public issue.

Before opening a PR:
- keep architecture boundaries intact
- add or update tests for behavior changes
- keep lint, detekt, and snapshot verification green
- check that shared code still compiles for iOS (`make ios` on a Mac, or let CI run it)
- include screenshots for visible UI changes

Project contribution docs:
- [CONTRIBUTING.md](CONTRIBUTING.md)
- [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- [SECURITY.md](SECURITY.md)

## License

This project is licensed under the MIT License.
See the [LICENSE](LICENSE) file for details.
