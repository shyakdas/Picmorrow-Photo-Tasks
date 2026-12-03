# Picmorrow: guide for Claude

Picmorrow turns a photo into a lightweight task ("where I parked", "buy this", "collect that")
with an optional reminder. Android only today, single `:androidApp` module, Jetpack Compose + Material 3.
A Kotlin Multiplatform migration is planned in `docs/kmp-migration-plan.md`.

**Read this file first and do not re-read the whole tree.** Find files with
`scripts/codemap.sh [main|test|androidTest] [path-filter]`, which prints every Kotlin file
with its line count and top-level declarations. Open only the files a change touches.
Deeper detail: `docs/architecture.md`.

## Build and verify

JDK 21 (CI), Gradle 9.4.1 wrapper, AGP 9.2.1, Kotlin 2.2.10, KSP 2.3.10.
compileSdk/targetSdk 36, minSdk 30. Package/namespace `com.picmorrow`.

| Goal | Command |
| --- | --- |
| Build debug APK | `./gradlew :androidApp:assembleDebug` |
| Lint + static analysis | `make lint` = `./gradlew ktlintCheck detekt :androidApp:lintDebug` |
| Unit tests | `make test` = `./gradlew testDebugUnitTest` |
| One test class | `./gradlew testDebugUnitTest --tests '*HomeViewModelTest'` |
| Snapshot verify / record | `./gradlew verifyPaparazziDebug` / `recordPaparazziDebug` |
| Instrumented tests compile | `./gradlew :androidApp:compileDebugAndroidTestKotlin` |
| Coverage | `make coverage` (Jacoco, excludes screens/components/theme) |
| Everything CI runs | `make ci` plus `verifyPaparazziDebug` |

Lint runs with `warningsAsErrors = true`; ktlint auto-fix: `./gradlew ktlintFormat`.
Detekt config: `config/detekt/detekt.yml` (MagicNumber on, LongMethod 60, Composable naming allowed).

## Layout (one module, feature-first, MVVM + Clean)

```
androidApp/src/main/java/com/picmorrow/
  MainActivity.kt          splash, edge-to-edge, theme, picks start destination
  MainViewModel.kt         Loading -> Introduction (no tasks) | Home
  PicmorrowApplication.kt  startKoin { workManagerFactory(); modules(appModule) }
  di/AppModule.kt          the ONLY Koin module: every binding lives here
  navigation/              AppDestination (string routes) + PicmorrowNavHost
  core/common/             date formatting, AppLinks, permission helpers (Context ext)
  core/data/local/         AppDatabase (Room, v4, auto-migrations 1->4)
  ui/theme/                Color.kt, Type.kt, Theme.kt (PicmorrowTheme, isPicmorrowDarkTheme())
  ui/adaptive/             AdaptiveLayoutInfo + LocalAdaptiveLayoutInfo (width class, hinge, tabletop)
  feature/
    onboarding/   Welcome screen (first launch)
    home/         Active / Completed tabs, HomeViewModel combines two Flows
    completed/    CompletedScreen (used inside Home)
    camera/       CameraX capture, permission flow, category selector
    phototasks/   core feature: entity/DAO, repository, reminders, New Task form, shared list UI
    taskdetails/  view a task, complete (optionally save to gallery), delete
    settings/     theme (DataStore), notifications, camera shortcut, About, Privacy
```

Inside a feature: `data/` (Room, DataStore, Android impls) -> `domain/` (models, repo
interfaces, use cases, pure Kotlin) <- `presentation/` (`XxxViewModel.kt`, `model/` UI state,
`screen/` Route + Screen, `components/`). `phototasks/presentation/common/` holds UI shared by
Home, Completed and Camera (PhotoTaskCard, PhotoTaskList, empty state, `PhotoTaskCategory`).

## Data flow cheat sheet

- **Task storage**: `PhotoTaskEntity` (table `photo_tasks`) -> `PhotoTaskDao` -> `PhotoTaskRepositoryImpl`,
  which implements 4 narrow interfaces: `PhotoTaskRepository` (save), `PhotoTaskListingRepository`
  (observe active/completed, complete), `PhotoTaskStatusRepository` (hasTasks),
  `PhotoTaskDetailsRepository` (find, complete with gallery flag, delete). Domain model `PhotoTask`.
- **Photos**: CameraScreen writes `filesDir/photos/picmorrow-<millis>.jpg`; the path travels in the
  `new-photo-task?photoPath=&category=` route. `TaskPhotoStorage` (`AndroidTaskPhotoStorage`)
  copies to MediaStore `Pictures/Picmorrow` (idempotent) and deletes local files.
- **Reminders**: `TaskReminderScheduler` (domain) -> `AndroidTaskReminderScheduler` enqueues unique
  WorkManager work `photo-task-reminder-<id>` -> `TaskReminderWorker` -> `TaskReminderDelivery`
  (skips if task completed or reminder changed) -> `AndroidTaskReminderNotifier` (channel
  `task_reminders`, tap opens `task-detail/<id>` via `MainActivity.EXTRA_START_DESTINATION`).
  WorkManager's default initializer is removed in the manifest; Koin's `workManagerFactory()` builds workers.
- **Theme**: `ThemePreferencesDataSource` (DataStore `settings`, key `theme_mode`) ->
  `ThemePreferenceRepository` -> Observe/SetThemeModeUseCase -> `ThemeSettingsViewModel`
  (also read by MainActivity to pick dark/light).
- **Camera permission**: `CameraPermissionRequestTracker` (SharedPreferences) +
  `resolveCameraPermissionState()` -> Granted / Requestable / Rationale / PermanentlyDenied.

## Where to change what

| Task | Touch |
| --- | --- |
| New screen | `feature/<x>/presentation/{screen,model,components}`, add `AppDestination` + `composable()` in `PicmorrowNavHost`, `viewModelOf(::XViewModel)` in `di/AppModule.kt` |
| New DB column/table | Entity + DAO, bump `version` in `AppDatabase`, add `AutoMigration(from, to)`, build once so `androidApp/schemas/.../<n>.json` is generated and commit it, update `AppDatabaseTest` / `PhotoTaskDatabaseTest` |
| New repository method | domain interface in `phototasks/domain/repository`, impl in `PhotoTaskRepositoryImpl` |
| New use case | `feature/<x>/domain/usecase`, register with `factoryOf(::X)` |
| Strings | `androidApp/src/main/res/values/strings.xml` (129 strings, English only) |
| Colors / typography | `ui/theme/Color.kt`, `Type.kt`; per-screen palettes in `*Colors.kt` (e.g. `HomeColors`, `NewPhotoTaskColors`) |
| Reminder behaviour | `phototasks/data/reminder/*` |
| Gallery export | `taskdetails/data/AndroidTaskPhotoStorage.kt` |
| Settings items | `settings/presentation/screen/SettingsScreen.kt` (+ `SettingsRoute.kt` for Android intents/shortcut) |
| Tablet/foldable layout | read `LocalAdaptiveLayoutInfo.current.useWideLayout` |

## Conventions

- Koin 4.1 (not Hilt). ViewModels get deps by constructor; screens call `koinViewModel()` in the
  `XxxRoute` composable, which passes plain state + lambdas to a stateless `XxxScreen`.
- UI state: `MutableStateFlow` + `asStateFlow()`, or `stateIn(WhileSubscribed(5_000))`.
  Sealed interfaces for screen states (`TaskDetailsUiState`, `MainUiState`). One-shot events via `Channel`.
- Catch `CancellationException` and rethrow before a generic `catch (Exception)`
  (with `@Suppress("TooGenericExceptionCaught")`).
- Time is epoch millis `Long` (`reminderAtMillis`, `completedAtMillis`, `capturedAtMillis`).
- Classes are `internal` where possible; constants in `private companion object` with PascalCase names.
- Domain must not import Android/Compose/Room (exception today: `SavePhotoTaskUseCase` uses `java.io.File`).
- Commits/PR titles: Conventional Commits, lowercase subject (`feat(tasks): add x`); PR body >= 20 chars
  (enforced by `.github/workflows/pr-rules.yml`). Branch prefixes `feat/ fix/ chore/ docs/ test/ refactor/`.

## Tests

- `androidApp/src/test` (30 files): ViewModel tests with fakes + `kotlinx-coroutines-test`, repository tests,
  `AppDatabaseTest`, Paparazzi screenshot tests `*ScreenshotTest.kt` (Pixel 5, light + dark).
  Golden images in `androidApp/src/test/snapshots/images/`. Any UI change needs `recordPaparazziDebug` and
  committing the new PNGs.
- `androidApp/src/androidTest` (9 files): Compose UI tests per screen, `PhotoTaskDatabaseTest`,
  `PhotoTaskSaveIntegrationTest`.
- Mockito only in `AndroidTaskPhotoStorageTest`; elsewhere hand-written fakes.

## Other places

- CI: `.github/workflows/` (`pr-quality-checks.yml` lint/tests/snapshots on PRs to main,
  `build-apk-main.yml` signed AAB, `nightly.yml`, `pr-rules.yml`). Release signing via env vars
  `KEYSTORE_PATH`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.
- Play listing: `fastlane/metadata/`, `docs/play-store-release-checklist.md`; privacy page `docs/privacy-policy.html` (GitHub Pages).
- Agent skills: `.claude/skills/` (project workflows) and `.agents/skills/` (Google Android skills:
  camerax, edge-to-edge, permissions, play policy, styles, testing-setup).
- `core/database`, `core/model`, `core/network`, `core/ui` and `phototasks/data/{datasource,mapper}` are
  empty placeholders (`.gitkeep`). There is no networking in the app.
