# Picmorrow Architecture

Picmorrow is a Kotlin Multiplatform app for Android and iOS. It follows MVVM with Clean
Architecture and a feature-first package layout. Almost all code, including the Compose
Multiplatform UI, lives in `:shared`; the Android and iOS apps only start the app and provide
platform services. For a file-by-file map run `scripts/codemap.sh`. For the short version and
"where to change what", see `CLAUDE.md` at the repository root.

## Modules

```text
androidApp/   com.android.application (applicationId com.picmorrow)
              MainActivity, PicmorrowApplication, AppModule, AlarmManager reminders, MediaStore export
shared/       kotlin multiplatform + com.android.kotlin.multiplatform.library + Compose Multiplatform
  commonMain  domain, Room database, DataStore, repositories, ViewModels, screens, navigation, theme
  androidMain CameraX, Android permissions and intents, java.time formatting, Room builder
  iosMain     AVFoundation camera, local notifications, photo library, NSDateFormatter, PicmorrowIos
iosApp/       Xcode project: SwiftUI shell hosting the shared ComposeUIViewController
```

`iosApp` builds the static `Shared` framework through the `:shared:embedAndSignAppleFrameworkForXcode`
script phase. Compose resources are copied into the app bundle by the same task.

## Package layout (shared/commonMain)

```text
com.picmorrow
├── PicmorrowApp / MainViewModel
├── core
│   ├── common        AppDateFormat (expect formatDate), AppLinks, AppVersion, PhotoPreviewDecoder
│   └── data          AppDatabase (Room v4, @ConstructedBy), SettingsDataStore
├── di                sharedDataModule (+ expect platformDataModule), sharedUiModule (ViewModels)
├── navigation        AppDestination, PicmorrowNavHost, RouteEncoding
├── ui
│   ├── theme         Color, Type, Theme
│   ├── adaptive      AdaptiveLayoutInfo (window size class, posture)
│   └── preview       PreviewUiMode
└── feature
    ├── onboarding    presentation
    ├── home          presentation + platform (notification permission effect)
    ├── completed     presentation
    ├── camera        presentation + platform (CameraCaptureController, CameraPreview, CameraPermissionController)
    ├── phototasks    data (Room, repository, reminder delivery) + domain + presentation
    ├── taskdetails   domain (TaskPhotoStorage) + presentation
    └── settings      data (DataStore) + domain + presentation + platform (PlatformSettingsActions)
```

## Layer rules

- `presentation` owns Compose screens, UI state, UI events and ViewModels. Each screen is split into
  `XxxRoute` (gets the ViewModel with `koinViewModel()`, collects state, uses platform controllers)
  and a stateless `XxxScreen` (state + lambdas, previewable and snapshot-tested).
- `domain` owns business models, repository contracts and use cases. Pure Kotlin, no Compose or Room.
- `data` owns repository implementations, Room entities/DAOs and DataStore.
- `platform` packages hold interfaces and `@Composable expect fun rememberX()` factories for things
  each OS does differently. Android and iOS implement them in `androidMain` / `iosMain`.
- Platform services used by the domain (`TaskReminderScheduler`, `TaskPhotoStorage`,
  `PhotoFileChecker`) are interfaces bound per platform in Koin: `AppModule` on Android,
  `PicmorrowIos.iosAppModule` and `platformDataModule` on iOS.

Dependencies point inward:

```text
presentation -> domain <- data
```

## Navigation graph

String routes in `AppDestination`, JetBrains Navigation Compose 2.10. Route arguments are
percent-encoded with `encodeRouteArgument`.

```text
welcome ──(take first photo)──> camera ──(captured)──> new-photo-task?photoPath&category ──(saved)──> home
   └──(explore first)──> home ──> camera | settings ──> about | privacy-policy
                          └──> task-detail/{taskId}
```

`PicmorrowApp` chooses the start destination: `welcome` when there are no tasks, else `home`.
On Android, reminder notifications and the pinned camera shortcut pass a route in
`MainActivity.EXTRA_START_DESTINATION`. On iOS, a tapped reminder calls `PicmorrowIos.openRoute`,
which feeds the `deepLinkRoutes` flow that `PicmorrowNavHost` navigates to.

## Key flows

1. **Capture**: `CameraRoute` asks `CameraPermissionController` for permission, `CameraScreen` shows
   `CameraPreview` and calls `CameraCaptureController.capturePhoto`, which saves a JPEG in the app's
   private photos folder and returns its path.
2. **Save**: `NewPhotoTaskViewModel` -> `SavePhotoTaskUseCase` (validates title + file through
   `PhotoFileChecker`) -> `PhotoTaskRepositoryImpl.savePhotoTask` (insert + schedule reminder).
   Leaving the form deletes the abandoned capture through `TaskPhotoStorage.deleteLocalPhoto`.
3. **Remind**: Android sets one `AlarmManager` alarm per task (exact when "Alarms & reminders" is
   allowed, otherwise inexact but Doze-proof) -> `TaskReminderAlarmReceiver` -> `TaskReminderDelivery`
   (re-checks the DB) -> notification. `TaskReminderRescheduler` sets upcoming alarms again on app
   start, reboot, app update and exact-alarm grant. iOS schedules a local notification per
   task; completing or deleting the task removes it.
4. **Complete**: the check button on a Home task card, or Task Details. Completing cancels the
   reminder; Task Details can first copy the photo to the gallery.
5. **Theme**: DataStore `theme_mode` (`system|light|dark`) observed by `PicmorrowApp`.

## Persistence

| Store | Where | Content |
| --- | --- | --- |
| Room `picmorrow.db` | `core/data/local/AppDatabase.kt` | `photo_tasks` (id, photoPath, category, title, notes, reminderAtMillis, completedAtMillis, capturedAtMillis, isSavedToGallery) |
| Room schemas | `shared/schemas/com.picmorrow.core.data.local.AppDatabase/1..4.json` | exported for auto-migrations |
| DataStore `settings` | `ThemePreferencesDataSource` (Android `filesDir/datastore`, iOS Application Support) | `theme_mode` |
| SharedPreferences `camera_permission` | `CameraPermissionRequestTracker` (Android only) | `has_requested` |
| NSUserDefaults | `IosTaskPhotoStorage` (iOS only) | file names already exported to Photos |
| Files | Android `filesDir/photos/`, iOS `Documents/photos/` | captured JPEGs; Android stores the absolute path, iOS `photos/<name>` relative to Documents |
