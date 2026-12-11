# Picmorrow: guide for Claude

Picmorrow turns a photo into a lightweight task ("where I parked", "buy this", "collect that")
with an optional reminder. It is a Kotlin Multiplatform app for **Android and iOS** (no desktop):
one `:shared` module holds the domain, data, ViewModels and the Compose Multiplatform UI;
`:androidApp` and `iosApp/` are thin platform shells.

**Read this file first and do not re-read the whole tree.** Find files with
`scripts/codemap.sh [main|test|androidTest|<sourceSet>] [path-filter]`, which prints every Kotlin
file with its line count and top-level declarations (`main` = androidApp main + shared
commonMain/androidMain/iosMain). Open only the files a change touches. Deeper detail:
`docs/architecture.md`. Migration history: `docs/kmp-migration-plan.md`.

## Build and verify

JDK 21, Gradle 9.4.1 wrapper, AGP 9.2.1, Kotlin 2.4.21, KSP 2.3.15, Compose Multiplatform 1.13.0.
compileSdk 37.1 (needed by AndroidX Compose 1.13), targetSdk 36, minSdk 30, iOS 16+.
Package/namespace `com.picmorrow` (shared Android namespace `com.picmorrow.shared`).

| Goal | Command |
| --- | --- |
| Build debug APK | `./gradlew :androidApp:assembleDebug` |
| Lint + static analysis | `make lint` = `./gradlew ktlintCheck detekt :androidApp:lintDebug` |
| Unit tests | `make test` = `./gradlew :shared:testAndroidHostTest testDebugUnitTest` |
| One test class | `./gradlew testDebugUnitTest --tests '*HomeViewModelTest'` |
| Snapshot verify / record | `./gradlew verifyPaparazziDebug` / `recordPaparazziDebug` |
| Instrumented tests compile | `./gradlew :androidApp:compileDebugAndroidTestKotlin` |
| iOS (macOS + Xcode only) | `make ios` = `:shared:iosSimulatorArm64Test` + simulator `xcodebuild` |
| iOS Kotlin compile only | `./gradlew :shared:compileKotlinIosSimulatorArm64` |
| Coverage | `make coverage` (Jacoco, excludes screens/components/theme) |
| Everything CI runs | `make ci` plus `verifyPaparazziDebug` (and `make ios` on macOS) |

Lint runs with `warningsAsErrors = true`; ktlint auto-fix: `./gradlew ktlintFormat` (ktlint only
checks the shared KMP source sets; `.editorconfig` sets the `intellij_idea` style with trailing commas).
Detekt config: `config/detekt/detekt.yml` (MagicNumber on, LongMethod 60, LongParameterList 6,
ReturnCount 2, file name must match a single top-level class). On Linux the iOS tasks are skipped.

## Layout

```
androidApp/src/main/java/com/picmorrow/
  MainActivity.kt          splash, edge-to-edge, hosts PicmorrowApp, reads EXTRA_START_DESTINATION
  PicmorrowApplication.kt  startKoin { modules(appModule) }, then reschedules upcoming reminders
  di/AppModule.kt          includes(sharedDataModule, sharedUiModule) + Android-only bindings
  feature/phototasks/data/reminder/  AlarmManager scheduler, alarm/boot receivers, notifier
  feature/taskdetails/data/          AndroidTaskPhotoStorage (MediaStore)
shared/src/
  commonMain/kotlin/com/picmorrow/
    PicmorrowApp.kt        shared root: theme, MainViewModel start screen, NavHost, deep links
    MainViewModel.kt       Loading -> Introduction (no tasks) | Home
    di/                    sharedDataModule (repos, use cases, DB) + sharedUiModule (ViewModels)
    navigation/            AppDestination (string routes, encodeRouteArgument) + PicmorrowNavHost
    core/common/           AppDateFormat (expect formatDate), AppLinks, AppVersion, PhotoPreviewDecoder
    core/data/             AppDatabase (Room KMP, v4), SettingsDataStore factory
    ui/theme, ui/adaptive  PicmorrowTheme, LocalAdaptiveLayoutInfo
    feature/<x>/           data / domain / presentation, plus platform/ for expect APIs
  commonMain/composeResources/  strings.xml, vector drawables, onboarding PNGs -> Res.*
  androidMain/             actuals: CameraX, permissions, settings intents, java.time, Room builder
  iosMain/                 actuals: AVFoundation camera, UNUserNotificationCenter reminders,
                           PHPhotoLibrary export, NSDateFormatter; app/PicmorrowIos.kt (Swift entry)
  commonTest/              repository, use case, delivery and model tests (kotlin.test)
  schemas/                 Room schema JSON (1..4)
iosApp/                    Xcode project: iOSApp.swift (Koin start, notification delegate), ContentView
```

Features: onboarding, home, completed, camera, phototasks (core: entity/DAO, repository, reminders,
New Task form, shared list UI), taskdetails, settings. Inside a feature: `data/` -> `domain/`
(pure Kotlin) <- `presentation/` (`XxxViewModel.kt`, `model/`, `screen/` Route + Screen,
`components/`) and `platform/` (interfaces + `expect` composables implemented per platform).

## Data flow cheat sheet

- **Task storage**: `PhotoTaskEntity` (`photo_tasks`) -> `PhotoTaskDao` -> `PhotoTaskRepositoryImpl`
  (4 narrow interfaces: save, listing, status, details). Android builds the DB with
  `Room.databaseBuilder`; iOS uses `BundledSQLiteDriver` in Application Support (DataStore too).
- **Photos**: Android writes `filesDir/photos/picmorrow-<millis>.jpg` (absolute path stored), iOS
  `Documents/photos/...` (redrawn upright, stored relative to Documents as `photos/<name>`). The path
  travels in `new-photo-task?photoPath=&category=`. iOS resolves it with `resolvePhotoPath`, which also
  re-roots older absolute paths after a container move. `TaskPhotoStorage` exports to the gallery (MediaStore
  `Pictures/Picmorrow` / PHPhotoLibrary add-only) and deletes local files.
- **Reminders**: `TaskReminderScheduler` (domain). Android: one `AlarmManager` alarm per task
  (`setExactAndAllowWhileIdle` with SCHEDULE_EXACT_ALARM, else `setAndAllowWhileIdle`) ->
  `TaskReminderAlarmReceiver` -> `TaskReminderDelivery` -> notifier (high-importance channel
  `task_reminders_alerts`). `TaskReminderRescheduler` re-sets alarms on app start and from
  `TaskReminderRescheduleReceiver` (boot, update, exact-alarm grant). Do not go back to WorkManager:
  its delays are hints and reminders arrived hours late or never. iOS: `IosTaskReminderScheduler` local notification with the same id;
  the Swift delegate passes `userInfo["route"]` to `PicmorrowIos.openRoute`, which navigates.
- **Theme**: DataStore `settings` / `theme_mode` -> `ThemePreferenceRepository` ->
  `ThemeSettingsViewModel`, read by `PicmorrowApp`.
- **Camera**: `CameraPermissionController` (Android tracker in SharedPreferences, iOS AVAuthorizationStatus)
  -> Granted / Requestable / Rationale / PermanentlyDenied; `CameraCaptureController` + `CameraPreview`.
- **Settings integrations**: `PlatformSettingsActions` (notification status/settings, camera shortcut;
  the shortcut row is hidden on iOS).

## Where to change what

| Task | Touch |
| --- | --- |
| New screen | `shared/.../feature/<x>/presentation/{screen,model,components}`, `AppDestination` + `composable()` in `PicmorrowNavHost`, `viewModelOf(::XViewModel)` in `di/SharedUiModule.kt` |
| Platform API in UI | interface + `@Composable expect fun rememberX()` in `feature/<x>/platform/`, actuals in androidMain and iosMain |
| New DB column/table | Entity + DAO, bump `version`, add `AutoMigration`, build so `shared/schemas/.../<n>.json` is generated and commit it, update tests (`room-schema-change` skill) |
| New repository method / use case | domain interface in `phototasks/domain/...`, impl in `PhotoTaskRepositoryImpl`; register in `SharedDataModule` |
| Strings / images | `shared/src/commonMain/composeResources/` (`Res.string.x`, `Res.drawable.x`). No `\'` escapes and no `@android:color/...` in vectors. Only launcher, splash, notification icon and channel strings stay in `androidApp/src/main/res` |
| Home screen widget | Shared `ObserveNextReminderUseCase`; Android Glance in `androidApp/.../feature/widget`; iOS `NextReminderWidgetBridge` + `iosApp/NextReminderWidget/` (see `docs/home-screen-widget.md`) |
| Colors / typography | `ui/theme/Color.kt`, `Type.kt`; per-screen palettes in `*Colors.kt` |
| Android reminders / gallery | `androidApp/.../phototasks/data/reminder/*`, `taskdetails/data/AndroidTaskPhotoStorage.kt` |
| Push messages (FCM) | `shared/.../feature/pushmessages/domain/PushMessages.kt` (topic, screens a tap may open), `androidApp/.../pushmessages/data/*`, `iosApp/iosApp/PushMessaging.swift`; how to send: `docs/push-notifications.md` |
| iOS reminders / gallery / camera | `shared/src/iosMain/.../IosTaskReminderScheduler.kt`, `IosTaskPhotoStorage.kt`, `CameraCaptureController.ios.kt` |
| iOS app shell, plist, icon | `iosApp/iosApp/` (`Info.plist`, `Assets.xcassets`), `iosApp/Configuration/Config.xcconfig` (TEAM_ID, version) |
| Tablet/foldable layout | read `LocalAdaptiveLayoutInfo.current.useWideLayout` |
| Announcement banner | Remote Config `announcement_*` keys in `RemoteText`, `feature/announcement/*`, shown from `PicmorrowApp`; how to post one: `docs/announcement-banner.md` |
| Web links (App Links, Universal Links) | `navigation/WebLinks.kt` (routes), `MainActivity` intent filter, `iosApp/Configuration/iosApp.entitlements`, `ContentView.onOpenURL`; host files in `docs/web-links/` |
| A/B test | `Experiment` in `core/experiments/Experiments.kt`, read with `ExperimentAssignments.variant()`; console steps in `docs/ab-testing.md` |

## Conventions

- Koin 4.1 (not Hilt). ViewModels get deps by constructor; `XxxRoute` calls `koinViewModel()`
  (`org.koin.compose.viewmodel`) and passes plain state + lambdas to a stateless `XxxScreen`.
- commonMain must not use `android.*`, `java.*`, `System.currentTimeMillis()`, `R.*` or `Log`:
  use `kotlin.time.Clock` (`@OptIn(ExperimentalTime::class)`), kotlinx-datetime, `Res.*`, Kermit,
  or an expect/interface. Domain stays free of Compose and Room.
- UI state: `MutableStateFlow` + `asStateFlow()`, or `stateIn(WhileSubscribed(5_000))`. Sealed
  interfaces for screen states. One-shot events via `Channel`.
- Catch `CancellationException` and rethrow before a generic `catch (Exception)`.
- Time is epoch millis `Long`. Constants in `private companion object` (or top level) with PascalCase names.
- Commits/PR titles: Conventional Commits, lowercase subject (`feat(tasks): add x`); PR body >= 20 chars
  (`.github/workflows/pr-rules.yml`). Branch prefixes `feat/ fix/ chore/ docs/ test/ refactor/`.
  PRs target `main`.

## Tests

- `shared/src/commonTest`: ViewModel tests with fakes (`kotlin.test`, `Dispatchers.setMain`), repository,
  use case, reminder delivery and model tests; run on the Android host (`:shared:testAndroidHostTest`)
  and the iOS simulator (`:shared:iosSimulatorArm64Test`).
- `shared/src/iosTest`: iOS-only logic (photo path resolution, reminder timing); simulator only.
- `androidApp/src/test`: JVM/Android tests (`NewPhotoTaskViewModelTest` with real files, workers,
  MediaStore storage), `AppModuleTest` (Koin graph), database tests and
  Paparazzi `*ScreenshotTest.kt` (Pixel 5, light + dark). Goldens in `androidApp/src/test/snapshots/images/`;
  any UI change needs `recordPaparazziDebug` and committing the PNGs. Paparazzi reads Compose resources
  from the shared module's generated assets (wired in `androidApp/build.gradle.kts`).
- `androidApp/src/androidTest`: Compose UI tests per screen, `PhotoTaskDatabaseTest`,
  `PhotoTaskSaveIntegrationTest` (strings via `org.jetbrains.compose.resources.getString`).
- `regression/`: Python regression suite (pytest + Appium, page objects in `regression/picmorrow/pages/`).
  Journeys plus value checks on fixed photos (`regression/fixtures/cases.yaml`): title, notes, category,
  parking spot and deadline reminder. Locators use the visible strings, so renaming a string in
  `strings.xml` that a page object uses needs the same change there. See `regression/README.md`.

## Other places

- CI: `.github/workflows/pr-quality-checks.yml` (lint, unit tests + coverage, snapshots and emulator UI tests
  on Ubuntu; iOS simulator tests + app build on macOS). A `changes` job runs only the platform a PR touches:
  `androidApp/` or `androidMain` = Android jobs, `iosApp/` or `iosMain` = iOS job, shared code/build/CI = all, `build-apk-main.yml` (signed AAB), `play-release.yml` (tag `v*` or manual run: signed AAB with versionCode 100+run number to a Play track, needs `PLAY_SERVICE_ACCOUNT_JSON`), `nightly.yml`, `pr-rules.yml`, `regression.yml` ("regression" PR label or manual run: unit tests, Maestro and the Appium suite; fails on any failure) and `pages.yml` (GitHub Pages: `docs/` at the root, so the privacy policy stays up, and the latest regression report under `/regression/`; comments the link on the PR). `cut-release.yml` (manual: release branch, version, Play notes via `scripts/release_notes.py`, release PR and regression; tagging and Play Release wait for approval in the `release` environment, see `docs/releasing.md`).
  Release signing via env vars `KEYSTORE_PATH`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.
- Play listing: `fastlane/metadata/`, `docs/play-store-release-checklist.md`; privacy page `docs/privacy-policy.html`.
- Agent skills: `.claude/skills/` (project workflows) and `.agents/skills/` (Google Android skills).
- The app's only network traffic is Firebase (Analytics, Crashlytics, Performance, Remote Config) and Play
  in-app updates; usage data and crash reports can be turned off in Settings > Privacy (`DataSharingRepository`,
  `TelemetryConsent`). Events: `docs/analytics-events.md`. Never send photo text, titles or notes.
- Photo text reading (`PhotoTextReader`) runs on the device: ML Kit bundled Latin + Devanagari text recognition
  on Android (merged by `mergeDevanagariLines`), Apple Vision on iOS. A photo whose text gives no suggestion is
  labeled on the device (`PhotoLabeler`: ML Kit image labeling / Vision `VNClassifyImageRequest`) and
  `SuggestTaskFromLabelsUseCase` turns the labels into a title.
