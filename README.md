<!-- Copyright (c) 2026 shyakdas -->

# Picmorrow

[![PR Checks](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/pr-quality-checks.yml/badge.svg)](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions)
[![Nightly Build](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/nightly.yml/badge.svg)](https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions)
[![Dependabot](https://img.shields.io/badge/dependabot-enabled-brightgreen)](https://github.com/shyakdas/Picmorrow-Photo-Tasks/security/dependabot)
[![Coverage](https://codecov.io/gh/shyakdas/Picmorrow-Photo-Tasks/branch/main/graph/badge.svg)](https://codecov.io/gh/shyakdas/Picmorrow-Photo-Tasks)

**Point. Snap. Done.**

Picmorrow is an open-source Android and iOS app for turning photos into clear, lightweight tasks.

- Brand name: `Picmorrow`
- Play Store title: `Picmorrow: Photo Tasks`
- Launcher label: `Picmorrow`

## Project Overview

Picmorrow is for users who want:
- a quick way to capture photo-based tasks
- a clean Android and iOS experience built with Compose Multiplatform
- local-first foundations that can grow into reminders, organization, and task workflows
- an open-source codebase with clear contribution standards

### Features

- Capture a photo and turn it into a task with a category (Parking, Buy, Collect), title and notes
- The photo fills in the task: its text is read on the device (ML Kit on Android, Apple Vision on iOS, free and offline), shown with a scan animation, and typed into the title and notes
- Optional reminders: quick presets or a custom date and time, delivered as a notification that opens the task
- Active and Completed lists with category filters
- Complete a task and optionally save its photo to the device gallery
- Light, dark or system theme
- Layouts that adapt to tablets and foldables
- Android only: a home-screen shortcut that opens the camera directly

Everything stays on the device: no account, no network access, no analytics.

## Tech Stack

- Kotlin Multiplatform (Android + iOS), Kotlin 2.4
- Compose Multiplatform 1.13 + Material 3, Compose resources
- JetBrains Navigation Compose and lifecycle ViewModel
- Room (KMP) and DataStore for local storage
- Koin for dependency injection
- kotlinx-coroutines, kotlinx-datetime, Kermit logging
- Android: CameraX, AlarmManager, MediaStore
- iOS: AVFoundation, UserNotifications, Photos (SwiftUI host app)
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

## CI

GitHub Actions in this repository run:
- PR quality checks: lint and static analysis, unit tests with coverage, Paparazzi snapshots
  (Ubuntu), and iOS simulator tests plus an `iosApp` build (macOS)
- PR title and description validation
- nightly validation
- signed Android App Bundle build on `main`
- Dependabot dependency update checks

Workflows:
- `.github/workflows/pr-quality-checks.yml`
- `.github/workflows/pr-rules.yml`
- `.github/workflows/nightly.yml`
- `.github/workflows/build-apk-main.yml`

Signed release builds require these repository secrets:
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

## Repository Rules

Recommended GitHub branch protection for `main`:
- require pull requests before merging
- require at least one approving review
- require CODEOWNERS review
- require status checks to pass before merging
- require branches to be up to date before merging
- require conversation resolution before merging
- block force pushes
- block deletions

Recommended required checks:
- `Validate PR title & description`
- `Lint & Static Analysis`
- `Unit Tests & Coverage`
- `Snapshot Tests`
- `iOS Build & Tests`

## Contributing

Contributions are welcome, but consistency matters.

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
