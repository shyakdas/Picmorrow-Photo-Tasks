# Home screen widget

A small home screen widget shows the next upcoming reminder (the earliest uncompleted task whose
reminder is still in the future), or an empty state that opens the camera.

- **Shared:** `ObserveNextReminderUseCase` (`feature/widget/domain`) watches active tasks and
  emits the next reminder whenever it changes.
- **Android (Glance):** `NextReminderWidget` / `NextReminderWidgetReceiver` in
  `androidApp/.../feature/widget`. `NextReminderWidgetUpdater` collects the use case from
  `PicmorrowApplication` and calls `updateAll`, so the widget refreshes when tasks change. A tap
  opens the task's details, or the camera when nothing is coming up. No setup needed.
- **iOS (WidgetKit):** `NextReminderWidgetBridge` (shared iosMain) writes the next reminder into
  the App Group `group.com.picmorrow.app`, and `iOSApp.swift` reloads timelines. The extension
  sources live in `iosApp/NextReminderWidget/`; the extension target and App Group still have to
  be created in Xcode once (see the README there). A tap opens the app.
