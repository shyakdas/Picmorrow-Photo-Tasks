# Picmorrow: Kotlin Multiplatform migration plan

Status: **done** for Android + iOS (no desktop). Written 2026-12-03 as a proposal; the sections
below are kept as the original plan. What actually shipped:

| PR | Change |
| --- | --- |
| #38 | Split into `androidApp` + `shared` (KMP library) modules |
| #39 | Domain, Room KMP, DataStore and repositories in `shared/commonMain`; `PhotoFileChecker` replaces `java.io.File` |
| #40 | ViewModels, navigation, theme and all screens on Compose Multiplatform 1.13; Compose resources; expect/actual platform pieces |
| #41 | `iosApp` Xcode project, AVFoundation camera, local-notification reminders, PHPhotoLibrary export |
| #42 | iOS job in CI, shared host tests in CI, docs and skills refreshed |

Differences from the plan:

- Kotlin 2.4.21 (Compose Multiplatform 1.13 klibs need it) and compileSdk 37.1 (AndroidX Compose 1.13).
- String routes stay, with a common `encodeRouteArgument` instead of `@Serializable` routes.
- Photo previews use an `expect fun decodePhotoPreview` (ImageDecoder / Skia) instead of Coil.
- `org.jetbrains.compose.material:material-icons-extended:1.7.3` is still used rather than copying icons.
- ViewModel and Paparazzi tests stay in `androidApp/src/test`; repository, use case and delivery
  tests run in `shared/src/commonTest` on both platforms.

## 1. Where the app stands

Picmorrow is in a good starting position:

- **Koin is already the DI** (no Hilt to replace). Koin 4.x is multiplatform.
- **No networking** (no Retrofit/OkHttp), so Ktor is not needed now. Add it only when a backend appears.
- **Room and DataStore** both have stable KMP versions; ViewModel, lifecycle and Navigation Compose have
  JetBrains multiplatform artifacts with the same `androidx` APIs.
- **Clean layering** with platform work already behind interfaces (`TaskReminderScheduler`,
  `TaskPhotoStorage`, `TaskReminderNotificationPublisher`).

What blocks sharing today (found by grepping the 109 main files):

| Blocker | Where | Fix |
| --- | --- | --- |
| `java.io.File` in domain | `SavePhotoTaskUseCase` | `PhotoFileChecker` interface (or okio `FileSystem`) |
| `System.currentTimeMillis()` | `PhotoTaskDraft`, `PhotoTaskEntity` defaults, `HomeViewModel`, `AndroidTaskReminderScheduler` | inject `kotlin.time.Clock` (Kotlin 2.1.20+) |
| `java.time` | `AppDateFormat`, `ReminderPreset`, reminder pickers | `kotlinx-datetime` + one `expect fun formatDate(...)` |
| Android date/time dialogs | `ReminderDateTimePicker` (`DatePickerDialog`, `TimePickerDialog`) | Material 3 `DatePicker` / `TimePicker` composables |
| `R.string` / `R.drawable` ids in state classes | `CameraUiState.captureStatusRes`, `PhotoTaskSaveUiState`, `WelcomeUiState.heroRes`, `PhotoTaskCategory`, `PhotoTaskEmptyStateConfig` | Compose resources: `StringResource` / `DrawableResource` types and `Res.*` |
| `android.util.Log` | `NewPhotoTaskViewModel` | Kermit logger |
| `Uri.encode` string routes | `AppDestination`, `PicmorrowNavHost` | type-safe `@Serializable` routes |
| `ImageDecoder` bitmap loading | `CapturedPhotoImage` | Coil 3 (multiplatform) loading a file path |
| `LocalContext` + intents in routes | `SettingsRoute` (notification settings, pinned shortcut), `CameraRoute`, `HomeRoute`, `TaskDetailsScreen` | `PlatformActions` / `PermissionController` interfaces |
| CameraX | `CameraScreen`, `CameraComponents` | `expect` camera preview composable; CameraX on Android, AVFoundation on iOS |
| WorkManager + notifications | `phototasks/data/reminder/*` | keep on Android; iOS uses `UNUserNotificationCenter` |
| MediaStore | `AndroidTaskPhotoStorage` | keep on Android; iOS uses `PHPhotoLibrary` |
| SharedPreferences | `CameraPermissionRequestTracker` | move into the permission controller (Android only concept) |
| `material-icons-extended` | 13 icons (`CameraAlt`, `Check`, `Settings`, ...) | JetBrains stopped publishing it after 1.7.x: copy the 13 icons as vector XML into `composeResources/drawable` |
| Paparazzi | 9 screenshot test classes | runs on Android JVM only; keep it for Android (see Phase 6) |

## 2. Target structure

AGP 9 no longer lets the Kotlin Multiplatform plugin share a module with `com.android.application`,
so the Android entry point gets its own module.

```text
Picmorrow/
├── androidApp/                 com.android.application, namespace com.picmorrow (applicationId unchanged)
│   └── src/main/               MainActivity, PicmorrowApplication, manifest, launcher icons, splash theme
├── shared/                     kotlin("multiplatform") + com.android.kotlin.multiplatform.library
│   │                           + org.jetbrains.compose + compose compiler + ksp + room
│   ├── src/commonMain/kotlin/  domain, repositories, Room DB/DAO/entities, ViewModels, Compose UI, navigation, Koin modules
│   ├── src/commonMain/composeResources/   strings, vector drawables, onboarding PNGs
│   ├── src/androidMain/kotlin/ WorkManager, notifications, MediaStore, CameraX preview, Android Koin module
│   ├── src/iosMain/kotlin/     UNUserNotificationCenter, PHPhotoLibrary, AVFoundation preview, MainViewController
│   ├── src/commonTest/         ViewModel, use case, repository tests (kotlin.test + coroutines-test)
│   └── schemas/                Room schemas (moved from app/schemas)
├── iosApp/                     Xcode project (SwiftUI shell hosting ComposeUIViewController)
└── build-logic/ (optional)     convention plugins for ktlint/detekt/Kotlin options
```

One `shared` module is enough for an app this size (about 8,000 lines of Kotlin). Split into
`shared:core` / `shared:feature-*` later only if build times demand it.

## 3. Library map

| Today (Android) | KMP replacement | Notes |
| --- | --- | --- |
| Jetpack Compose (BOM) | Compose Multiplatform (`org.jetbrains.compose`, 1.13.x at time of writing) | Same APIs; Material 3 via `compose.material3` |
| `material3-adaptive` | `org.jetbrains.compose.material3.adaptive:adaptive` | `currentWindowAdaptiveInfo()` keeps working |
| `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | `org.jetbrains.androidx.lifecycle:*` | `collectAsStateWithLifecycle` available in common |
| `navigation-compose` 2.9 | `org.jetbrains.androidx.navigation:navigation-compose` | Move to type-safe routes first (Phase 0) |
| Koin `koin-android`, `koin-androidx-compose` | `koin-core`, `koin-compose`, `koin-compose-viewmodel` in common; `koin-android` + `koin-androidx-workmanager` in androidMain | Already Koin, so only artifacts and module split change |
| Room 2.8 + `room-ktx` | Room 2.8 KMP (`room-runtime` in common) + `androidx.sqlite:sqlite-bundled` | Drop `room-ktx`. `androidx.room3` exists in alpha; stay on Room 2.x stable |
| DataStore Preferences | `datastore-preferences-core` (KMP) | `PreferenceDataStoreFactory.createWithPath` |
| `java.time` | `kotlinx-datetime` | |
| `System.currentTimeMillis` | `kotlin.time.Clock.System` | |
| `java.io.File` | okio `FileSystem.SYSTEM` or kotlinx-io | |
| `ImageDecoder` | Coil 3 `coil-compose` | Handles downsampling on both platforms |
| `android.util.Log` | Kermit | |
| CameraX | keep in androidMain; iOS `AVCaptureSession` in `UIKitView` | A library (e.g. CameraK) is optional; own `expect` keeps control |
| WorkManager | keep in androidMain; iOS `UNUserNotificationCenter` | Behind `TaskReminderScheduler` |
| MediaStore | keep in androidMain; iOS `PHPhotoLibrary` | Behind `TaskPhotoStorage` |
| Runtime permissions | own `PermissionController` interface (or moko-permissions / Calf) | Android keeps the existing rationale logic |
| JUnit4 + Mockito | `kotlin.test` + fakes in commonTest; JUnit/Mockito stay in Android tests | Only `AndroidTaskPhotoStorageTest` uses Mockito |
| Paparazzi | Paparazzi in `androidApp` tests (Phase 6); Roborazzi later if iOS/desktop snapshots are wanted | |
| Retrofit | not used. Ktor client if a backend is added | |
| Hilt | not used | |

## 4. Phases

### Phase 0: Android-only cleanup that makes code portable (1-2 PRs)

No new modules. Everything stays in `:app` and is tested as today.

1. Bump Kotlin to the latest 2.2.x/2.3.x (2.2.20+ is required for iOS with Compose Multiplatform) and keep
   KSP and the Compose compiler plugin aligned.
2. Add `kotlinx-datetime`; inject a `Clock` into `HomeViewModel`, `PhotoTaskRepositoryImpl`
   (for `capturedAtMillis` default) and `AndroidTaskReminderScheduler`. Remove `System.currentTimeMillis()`
   defaults from `PhotoTaskDraft` and `PhotoTaskEntity` (set them in the ViewModel/repository instead;
   Room column defaults stay).
3. Port `ReminderPreset.reminderTime` and `formatDate` to `kotlinx-datetime` (`formatDate` becomes the one
   `expect` later). Update `ReminderPresetTest`, `DateFormattingTest`.
4. Introduce `PhotoFileChecker` (domain) used by `SavePhotoTaskUseCase`; Android impl uses `File`.
5. Replace `DatePickerDialog`/`TimePickerDialog` with Material 3 `DatePicker`/`TimePicker` in a dialog.
6. Convert `AppDestination` to `@Serializable` type-safe routes (`data class TaskDetails(val taskId: Long)`,
   `data class NewPhotoTask(val photoPath: String, val category: String)`), keep the notification/shortcut
   deep link working by mapping `EXTRA_START_DESTINATION` to a route object.
7. Create `PlatformActions` (open notification settings, request camera shortcut, is shortcut pinned) and
   `PermissionController` (camera + notification state, request) interfaces with Android impls; routes call
   them instead of `LocalContext`.
8. Replace `Log` with Kermit. Replace `ImageDecoder` code in `CapturedPhotoImage` with Coil 3.
9. Copy the 13 Material icons into vector drawables and drop `material-icons-extended`.

**Done when:** `make ci` and `verifyPaparazziDebug` pass; `grep -rE "java\.time|System\.currentTimeMillis|java\.io\.File" app/src/main`
only matches Android implementation classes.

### Phase 1: Module split with an Android-only `shared` module (1 PR)

1. `git mv app androidApp`; update `settings.gradle.kts` (`include(":androidApp", ":shared")`),
   CI workflows (`:app:` tasks, artifact paths like `app/build/...`), `Makefile`, README.
2. Create `shared/build.gradle.kts` with `kotlin("multiplatform")`, `com.android.kotlin.multiplatform.library`
   and only the Android target:
   ```kotlin
   kotlin {
       androidLibrary {
           namespace = "com.picmorrow.shared"   // must differ from androidApp
           compileSdk = 36
           minSdk = 30
           androidResources { enable = true }
           withHostTestBuilder {}               // JVM unit tests for androidMain
       }
       sourceSets { commonMain.dependencies { /* ... */ } }
   }
   ```
3. Move ktlint/detekt config to apply to both modules (convention plugin or `subprojects {}`).
4. `androidApp` depends on `projects.shared`. Nothing moves yet besides build files.

**Done when:** `./gradlew :androidApp:assembleDebug :androidApp:bundleRelease` works and the signed AAB job is green.

### Phase 2: Domain to `commonMain` (1 PR)

Move with `git mv`, keeping packages:
`feature/*/domain/**`, `AppThemeMode`, `PhotoTaskCategory` (enum part), `ReminderPreset`,
`resolveCameraPermissionState`, `core/common/AppLinks`, `AppDateFormat` (+ `expect fun formatDate`).
Move their tests to `shared/src/commonTest` using `kotlin.test` (`SavePhotoTaskUseCaseTest`,
`AppThemeModeTest`, `ReminderPresetTest`, `CameraPermissionStateTest`, `PhotoTaskCategoryTest`).

**Done when:** `:shared:testAndroidHostTest` (or the host test task name your AGP shows) and all app tests pass.

### Phase 3: Data layer to `commonMain` (1-2 PRs)

1. **Room KMP.** Apply `ksp` + `androidx.room` plugins to `shared`, `room { schemaDirectory("$projectDir/schemas") }`,
   `git mv androidApp/schemas shared/schemas`. Add `room-runtime` + `sqlite-bundled` to `commonMain`,
   `add("kspAndroid", libs.androidx.room.compiler)` (iOS ksp configs come in Phase 7).
   Annotate `AppDatabase` with `@ConstructedBy(AppDatabaseConstructor::class)` and declare
   `expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase>`.
   Android builder in `androidMain` **must keep the same file name** so users keep their tasks:
   ```kotlin
   fun databaseBuilder(context: Context) = Room.databaseBuilder<AppDatabase>(
       context = context.applicationContext,
       name = context.getDatabasePath("picmorrow.db").absolutePath,
   )
   ```
   Build in common with `.setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO)`.
   Keep `version = 4` and the existing auto-migrations. `PhotoTaskDao` is already all `suspend`/`Flow`.
2. **DataStore.** Replace `preferencesDataStore` delegate with
   `PreferenceDataStoreFactory.createWithPath { path }`; Android path must stay
   `context.filesDir.resolve("datastore/settings.preferences_pb")` so the saved theme survives.
3. Move `PhotoTaskEntity`, `PhotoTaskDao`, `AppDatabase`, `PhotoTaskRepositoryImpl`,
   `ThemePreferencesDataSource`, `ThemePreferenceRepositoryImpl`, `TaskReminderDelivery` to `commonMain`.
   Android-only classes (`AndroidTaskReminderScheduler`, `AndroidTaskReminderNotifier`, `TaskReminderWorker`,
   `AndroidTaskPhotoStorage`, `CameraPermissionRequestTracker`) move to `androidMain`.
4. Split Koin: `commonModule` (repositories, use cases, ViewModels) + `expect val platformModule: Module`
   (Android: database builder, DataStore path, scheduler, notifier, photo storage, `workerOf(::TaskReminderWorker)`).
   `startKoin` stays in `PicmorrowApplication`. Port `AppModuleTest` to verify both modules.
5. Add an upgrade test: install the current release, create tasks, install the new build, confirm tasks and
   theme are still there (manual check on a device is fine, plus `PhotoTaskDatabaseTest`).

**Done when:** existing data survives an upgrade install; repository tests run from `commonTest` with an
in-memory Room DB (`Room.inMemoryDatabaseBuilder`) or fakes.

### Phase 4: ViewModels and navigation to `commonMain` (1 PR)

1. Switch to multiplatform lifecycle/ViewModel and navigation artifacts.
2. Move all `*ViewModel.kt` and `presentation/model/*` to `commonMain`. String/drawable ids become
   `StringResource` / `DrawableResource` (needs Phase 5 resources; do 4 and 5 together if simpler).
3. Move `AppDestination` + `PicmorrowNavHost` to `commonMain`; expose `@Composable fun PicmorrowApp(startRoute)`
   that wraps theme + adaptive info + nav host. `MainActivity` only calls `PicmorrowApp`.
4. Move ViewModel tests to `commonTest` (`MainViewModelTest`, `HomeViewModelTest`, `NewPhotoTaskViewModelTest`,
   `TaskDetailsViewModelTest`, `CameraViewModelTest`, `WelcomeViewModelTest`).

### Phase 5: Compose UI to Compose Multiplatform (1-2 PRs)

1. Apply `org.jetbrains.compose`. Move `res/values/strings.xml` (129 strings), `res/drawable/*.xml`
   vectors and `drawable-nodpi/onboarding_hero_*.png` to `shared/src/commonMain/composeResources/`.
   Keep launcher icons, `themes.xml` (splash), `backup_rules.xml`, `data_extraction_rules.xml` in `androidApp`.
2. Replace `stringResource(R.string.x)` with `stringResource(Res.string.x)` and
   `painterResource(R.drawable.x)` with `painterResource(Res.drawable.x)` (mechanical; 41 files).
3. Move `ui/theme`, `ui/adaptive`, `presentation/components`, `presentation/common/components`,
   `presentation/screen` to `commonMain`. `@Preview` works in common code with current Compose Multiplatform.
4. Camera: `expect @Composable fun CameraPreview(flashEnabled, onCapture: (path) -> Unit, ...)`.
   Android `actual` = current CameraX code from `CameraScreen.kt`. The permission UI stays common.
5. Replace `isSystemInDarkTheme`, `LocalActivity` and `WindowCompat` uses: status bar styling stays in `MainActivity`.

**Done when:** Android UI is unchanged pixel-for-pixel (Paparazzi verify passes or diffs are reviewed and re-recorded).

### Phase 6: Tests and CI for the new layout (1 PR)

- Paparazzi tests move to `androidApp/src/test` (they render the shared composables on the Android
  classpath). Golden PNGs move with `git mv`; re-record only if paths change the file names.
- Compose UI tests: move pure UI tests to `commonTest` with `runComposeUiTest`; keep
  `PhotoTaskSaveIntegrationTest` and `PhotoTaskDatabaseTest` in `androidApp/src/androidTest`.
- Update Jacoco to cover `shared` (or switch to Kover, which understands KMP).
- CI: add `./gradlew :shared:allTests` and, once iOS exists, a `macos-latest` job running
  `:shared:iosSimulatorArm64Test` and `xcodebuild` for `iosApp`.

### Phase 7: iOS app (2-3 PRs)

1. Add targets to `shared`: `iosArm64()`, `iosSimulatorArm64()` (skip `iosX64` unless Intel Macs matter),
   framework `baseName = "Shared"`, `isStatic = true`. Add `kspIosArm64` / `kspIosSimulatorArm64` for Room.
2. `iosMain`: `fun MainViewController() = ComposeUIViewController { PicmorrowApp(...) }`,
   `fun initKoin()` called from Swift, Room builder in `NSDocumentDirectory`, DataStore path in the documents dir.
3. Platform implementations:
   - `TaskReminderScheduler`: `UNUserNotificationCenter` with a `UNCalendarNotificationTrigger`, identifier
     `photo-task-reminder-<id>`; `cancel` removes the pending request. (iOS cannot run code at fire time, so
     the "skip if completed" check in `TaskReminderDelivery` relies on cancelling on complete/delete, which
     `PhotoTaskRepositoryImpl` already does.)
   - Notification tap: `UNUserNotificationCenterDelegate` passes the task route into `PicmorrowApp`.
   - `TaskPhotoStorage`: `PHPhotoLibrary.performChanges` to save, `NSFileManager` to delete.
   - Camera preview: `AVCaptureSession` + `AVCapturePhotoOutput` inside `UIKitView`, writes JPEG to the documents dir.
   - `PermissionController`: `AVCaptureDevice.requestAccessForMediaType`, `UNUserNotificationCenter.requestAuthorization`.
   - `PlatformActions`: open `UIApplicationOpenSettingsURLString`; hide the "camera shortcut" setting on iOS
     (or later implement a Home Screen quick action).
   - `formatDate`: `NSDateFormatter`.
4. `iosApp/Info.plist`: `NSCameraUsageDescription`, `NSPhotoLibraryAddUsageDescription`. App icon, launch screen.
5. Update `docs/privacy-policy.html` for iOS and add App Store metadata alongside `fastlane/metadata`.

**Done when:** the iOS app can capture a photo, save a task, get a reminder, open the task from the
notification, complete it with "save to Photos", and switch theme.

### Phase 8: Clean up

Remove empty `core/*` placeholders, update `CLAUDE.md`, `docs/architecture.md`, README tech stack and
`scripts/codemap.sh` output check, delete `ExampleUnitTest`/`ExampleInstrumentedTest`.

## 5. Risks and how to handle them

| Risk | Mitigation |
| --- | --- |
| Users lose tasks or theme after the Room/DataStore move | Keep file names and paths (Phase 3), keep schema version 4, run an upgrade install test before release |
| AGP 9 + KMP library plugin gaps (no build variants in `shared`, `debugImplementation` unsupported) | Use `androidRuntimeClasspath` for tooling; keep variant-specific code in `androidApp` |
| Paparazzi does not run in a KMP library module | Keep screenshot tests in `androidApp` (Phase 6) |
| Kotlin bump breaks KSP/Room/Compose compiler | Bump Kotlin alone in Phase 0 and get CI green before anything else |
| iOS reminders behave differently (no background re-check) | Cancel on complete/delete; re-schedule all pending reminders on app start |
| Compose Multiplatform UI looks slightly different on iOS (fonts, scrolling physics) | Accept for v1; snapshot iOS later with Roborazzi if needed |
| `material-icons-extended` not available for iOS | Vector copies (Phase 0) |

## 6. Suggested order and size

| Phase | Size | Can ship to Play Store after it |
| --- | --- | --- |
| 0 Cleanup | M | yes |
| 1 Module split | S | yes |
| 2 Domain | S | yes |
| 3 Data | M | yes, after upgrade test |
| 4 ViewModels + navigation | M | yes |
| 5 Compose Multiplatform UI | L | yes |
| 6 Tests + CI | S | yes |
| 7 iOS | L | Android unaffected; iOS beta via TestFlight |
| 8 Cleanup | S | yes |

## 7. References

- [Migrate KMP projects to AGP 9](https://kotlinlang.org/docs/multiplatform/multiplatform-project-agp-9-migration.html)
- [Android Gradle library plugin for KMP](https://developer.android.com/kotlin/multiplatform/plugin)
- [Set up Room for KMP](https://developer.android.com/kotlin/multiplatform/room) and the
  [Room KMP migration codelab](https://developer.android.com/codelabs/kmp-migrate-room)
- [Compose Multiplatform compatibility and versions](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html)
- [Paparazzi in KMP projects](https://dev.to/msfjarvis/writing-paparazzi-tests-for-your-kotlin-multiplatform-projects-ka4),
  [Roborazzi](https://github.com/takahirom/roborazzi/)
