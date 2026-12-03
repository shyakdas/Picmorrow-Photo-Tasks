# Picmorrow Architecture

Picmorrow follows MVVM with Clean Architecture and a feature-first package layout in a single
`:androidApp` module. For a file-by-file map run `scripts/codemap.sh`. For the short version and
"where to change what", see `CLAUDE.md` at the repository root.

## Package layout (current)

```text
com.picmorrow
├── MainActivity / MainViewModel / PicmorrowApplication
├── core
│   ├── common        AppDateFormat, AppLinks, PermissionExtensions (Context.has*Permission)
│   ├── data/local    AppDatabase (Room v4)
│   └── database, model, network, ui   (empty placeholders)
├── di                AppModule.kt (single Koin module)
├── navigation        AppDestination, PicmorrowNavHost
├── ui
│   ├── theme         Color, Type, Theme
│   └── adaptive      AdaptiveLayoutInfo (window size class, posture)
└── feature
    ├── onboarding    presentation only
    ├── home          presentation only (uses phototasks domain)
    ├── completed     presentation only
    ├── camera        data (permission tracker) + presentation (CameraX)
    ├── phototasks    data (Room, reminders) + domain + presentation (new task form, shared list UI)
    ├── taskdetails   data (MediaStore gallery export) + domain (TaskPhotoStorage) + presentation
    └── settings      data (DataStore) + domain (theme) + presentation (settings, about, privacy)
```

## Layer rules

- `presentation` owns Compose screens, UI state, UI events and ViewModels. Each screen is split into
  `XxxRoute` (gets the ViewModel with `koinViewModel()`, collects state, handles Android side effects)
  and a stateless `XxxScreen` (state + lambdas, previewable and snapshot-tested).
- `domain` owns business models, repository contracts and use cases. Pure Kotlin.
- `data` owns repository implementations, Room entities/DAOs, DataStore, WorkManager, MediaStore.
  Classes named `Android*` wrap a platform API behind a domain interface.
- `core` holds shared utilities that are not specific to a single feature.
- `navigation` owns destinations and route wiring. `di` owns all bindings.

Dependencies point inward:

```text
presentation -> domain <- data
```

The domain layer must not depend on Android framework APIs, Compose, databases or network clients.
Known exception: `SavePhotoTaskUseCase` checks the photo with `java.io.File` (to be moved behind an
interface during the KMP migration).

## Navigation graph

String routes in `AppDestination`, Navigation Compose 2.9.

```text
welcome ──(take first photo)──> camera ──(captured)──> new-photo-task?photoPath&category ──(saved)──> home
   └──(explore first)──> home ──> camera | settings ──> about | privacy-policy
                          └──> task-detail/{taskId}
```

`MainActivity` chooses the start destination: `welcome` when there are no tasks, else `home`.
Reminder notifications and the pinned camera shortcut pass a route in
`MainActivity.EXTRA_START_DESTINATION`.

## Key flows

1. **Capture**: `CameraRoute` resolves permission state, `CameraScreen` binds CameraX
   (`Preview` + `ImageCapture`), saves a JPEG under `filesDir`, navigates with the file path.
2. **Save**: `NewPhotoTaskViewModel` -> `SavePhotoTaskUseCase` (validates title + file) ->
   `PhotoTaskRepositoryImpl.savePhotoTask` (insert + schedule reminder). Leaving the form deletes
   the abandoned capture through `TaskPhotoStorage.deleteLocalPhoto`.
3. **Remind**: WorkManager one-time unique work per task -> `TaskReminderWorker` ->
   `TaskReminderDelivery` (re-checks DB) -> notification that deep-links to the task.
4. **Complete**: the check button on a Home task card, or Task Details. Completing cancels the reminder; Task Details can first
   copy the photo to `Pictures/Picmorrow` via MediaStore.
5. **Theme**: DataStore `theme_mode` (`system|light|dark`) observed by `MainActivity`.

## Persistence

| Store | Where | Content |
| --- | --- | --- |
| Room `picmorrow.db` | `core/data/local/AppDatabase.kt` | `photo_tasks` (id, photoPath, category, title, notes, reminderAtMillis, completedAtMillis, capturedAtMillis, isSavedToGallery) |
| Room schemas | `androidApp/schemas/com.picmorrow.core.data.local.AppDatabase/1..4.json` | exported for auto-migrations |
| DataStore `settings` | `ThemePreferencesDataSource` | `theme_mode` |
| SharedPreferences `camera_permission` | `CameraPermissionRequestTracker` | `has_requested` |
| Files | `context.filesDir/photos/` | captured JPEGs, path stored in the task |
