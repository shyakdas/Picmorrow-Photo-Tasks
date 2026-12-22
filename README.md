<!-- Copyright (c) 2026 shyakdas -->

<p align="center">
  <img src="docs/images/store/feature-graphic.png" alt="Picmorrow: Point. Snap. Done. On-device AI, photos stay on your phone." width="100%">
</p>

<p align="center">
  <b>Take a photo. Get a task.</b><br>
  Snap where you parked, a bill or a parcel slip. Picmorrow reads the photo on your phone and fills in the task for you.
</p>

<p align="center">
  <a href="https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/pr-quality-checks.yml"><img alt="PR checks" src="https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/pr-quality-checks.yml/badge.svg"></a>
  <a href="https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/nightly.yml"><img alt="Nightly build" src="https://github.com/shyakdas/Picmorrow-Photo-Tasks/actions/workflows/nightly.yml/badge.svg"></a>
  <a href="https://codecov.io/gh/shyakdas/Picmorrow-Photo-Tasks"><img alt="Coverage" src="https://codecov.io/gh/shyakdas/Picmorrow-Photo-Tasks/branch/main/graph/badge.svg"></a>
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>

<p align="center">
  <img alt="Kotlin Multiplatform" src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Compose Multiplatform" src="https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="Android 11+" src="https://img.shields.io/badge/Android-11%2B-3DDC84?style=flat-square&logo=android&logoColor=white">
  <img alt="iOS 16+" src="https://img.shields.io/badge/iOS-16%2B-555555?style=flat-square&logo=apple&logoColor=white">
  <img alt="On-device AI" src="https://img.shields.io/badge/AI-on--device-E8654A?style=flat-square">
</p>

<p align="center">
  <a href="#how-it-works">How it works</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#features">Features</a> ·
  <a href="#on-device-ai">On-device AI</a> ·
  <a href="#run-it">Run it</a> ·
  <a href="#how-it-is-built">How it is built</a> ·
  <a href="#contributing">Contributing</a>
</p>

> [!NOTE]
> Version 1.2.0 is in closed testing on Google Play. The iOS app is built from the same shared code and is not on the App Store.

## How it works

<table>
<tr>
<td width="50%"><a href="https://www.youtube.com/watch?v=D0iQwIuJKoU"><img src="https://img.youtube.com/vi/D0iQwIuJKoU/hqdefault.jpg" alt="Watch the 30-second Picmorrow demo on YouTube"></a></td>
<td valign="top">

1. **Point** your camera at anything you need to remember.
2. **Snap.** Picmorrow reads the photo and types the title, notes and category.
3. **Done.** Pick a reminder, or just keep it in your list. Tick it off when it's done.

[▶ Watch the 30-second demo](https://www.youtube.com/watch?v=D0iQwIuJKoU)

</td>
</tr>
</table>

| You snap | Picmorrow gives you |
| --- | --- |
| A parking pillar | A Parking task with the level and bay as a badge, like **B2 · C14** |
| A slip that says "Collect by 8 Dec" | A one-tap reminder suggestion for that date |
| A label in Hindi, Marathi or Nepali | A task with that text read for you |
| A plant, a tap, a jacket: no text at all | A title from what the photo shows |

## Screenshots

<table>
<tr>
<td width="33%"><img src="docs/images/store/01-point-snap-done.png" alt="Point. Snap. Done. Turn any photo into a task in seconds"></td>
<td width="33%"><img src="docs/images/store/02-snap-anything.png" alt="Snap anything you need to remember"></td>
<td width="33%"><img src="docs/images/store/03-ai-fills-it-in.png" alt="AI fills in the task for you"></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/store/04-reminders.png" alt="A nudge at the right time"></td>
<td width="33%"><img src="docs/images/store/05-photo-kept.png" alt="Your photo, right where you need it"></td>
<td width="33%"><img src="docs/images/store/06-clear-it.png" alt="Clear it when you're done"></td>
</tr>
</table>

Built from the app's own screenshot tests, with sample photos drawn into the photo slots.

## Features

**Tasks from photos**
- Title, notes and category filled in for you: Parking, Buy, Collect or Remember
- Deadlines found in the photo ("Expires 14:30") become a reminder suggestion
- Share a task as a picture card, or save its photo to your gallery

**Reminders that arrive**
- Quick presets, or your own date and time
- The notification opens the task with its photo
- A [home screen widget](docs/home-screen-widget.md) shows your next reminder

**Easy to live with**
- Active and Completed lists with category filters
- Light, dark or system theme, and text that follows your font size
- Layouts for phones, tablets and foldables
- On Android, a home screen shortcut that opens the camera

**Private by design**
- No account and no ads. Picmorrow never uploads your photos or the text read from them
- Anonymous usage statistics and crash reports can both be turned off in Settings
- Read the [privacy policy](https://shyakdas.github.io/Picmorrow-Photo-Tasks/privacy-policy.html) or [exactly what each SDK sends](docs/privacy-data-safety.md)

## On-device AI

Reading a photo needs no upload, no API key and no internet. It is machine learning on the phone, not a chat model: there is no LLM in the app.

```mermaid
flowchart LR
    P[Photo] --> T["PhotoTextReader<br>reads the text"]
    T -->|text found| S["SuggestTaskUseCase<br>title, notes, category, parking spot"]
    T -->|text found| D["FindDeadlineUseCase<br>dates and times"]
    T -->|no useful text| L["PhotoLabeler<br>what the photo shows"]
    L --> F["SuggestTaskFromLabelsUseCase<br>a title"]
    S --> N[New task]
    F --> N
    D -->|reminder suggestion| N
```

| | Reads text | Names what it sees |
| --- | --- | --- |
| **Android** | [ML Kit text recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android), Latin and Devanagari models bundled in the app | [ML Kit image labeling](https://developers.google.com/ml-kit/vision/image-labeling/android), bundled |
| **iOS** | [Apple Vision](https://developer.apple.com/documentation/vision/recognizing-text-in-images) `VNRecognizeTextRequest`, with Hindi, Marathi or Nepali where the iOS version supports them | Vision `VNClassifyImageRequest` |

Only the two readers are platform code. Everything that turns text into a task is plain Kotlin in `commonMain`, tested once for both platforms.

## Run it

You need JDK 21 and the latest stable Android Studio. No Firebase or signing files are needed: without them the build uses a placeholder that sends nothing anywhere.

```bash
git clone https://github.com/shyakdas/Picmorrow-Photo-Tasks.git
cd Picmorrow-Photo-Tasks
./gradlew :androidApp:assembleDebug
```

**On iOS** (macOS with Xcode 26 or later): open `iosApp/iosApp.xcodeproj`, pick a simulator and press Run. For a real iPhone, set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig` first.

Tests, CI and repository rules are in the [development guide](docs/development.md).

## How it is built

MVVM with Clean Architecture, one folder per feature. Nearly all code is shared, including the UI.

| Module | What is in it |
| --- | --- |
| `shared` | Domain, Room database, DataStore, repositories, ViewModels and the Compose screens, with small Android and iOS parts for the camera, permissions and photo reading |
| `androidApp` | Android shell: AlarmManager reminders, gallery export, widget, push messages |
| `iosApp` | Xcode project: a SwiftUI shell that hosts the shared UI |
| `regression` | Python suite (pytest and Appium) that runs before a release |

**Built with** Kotlin 2.5, Compose Multiplatform 1.13, Material 3, Room, DataStore, Koin, coroutines, CameraX and AVFoundation. **Checked with** ktlint, detekt, Paparazzi, Jacoco, Maestro and Appium.

| Read more | |
| --- | --- |
| [Architecture](docs/architecture.md) | Packages, dependency rules, navigation and storage |
| [Moving to Kotlin Multiplatform](docs/kmp-migration-plan.md) | How an Android-only app became a shared one |
| [Regression suite](regression/README.md) | How fixed test photos check what the app reads |
| [Releasing](docs/releasing.md) | From `main` to Google Play |

## Contributing

Found a bug or have an idea? [Open an issue](https://github.com/shyakdas/Picmorrow-Photo-Tasks/issues/new/choose). For code, start with [CONTRIBUTING.md](CONTRIBUTING.md) and the [code of conduct](CODE_OF_CONDUCT.md). Please report security problems privately, as [SECURITY.md](SECURITY.md) describes.

## License

[MIT](LICENSE) © 2026 shyakdas
