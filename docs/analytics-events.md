# Analytics events

Every event lives in `shared/.../core/analytics/AnalyticsEvent.kt` and goes to Firebase Analytics
through `AnalyticsTracker` (Android: `FirebaseAnalyticsTracker`, iOS: the Swift tracker in
`iosApp/iosApp/FirebaseTelemetry.swift`). Parameters are fixed words, counts or yes/no. Photo text,
task titles, notes and file paths are never sent.

Firebase also records `first_open`, `session_start`, `user_engagement` and `app_update` by itself.
The navigation host adds a `screen_view` for every screen, named by its route (`welcome`, `home`,
`camera`, `new-photo-task`, `task-detail`, `settings`, `about`, `privacy-policy`). Switching tabs on
Home adds one more: `home` for the active list and `completed` for the done list.

Events from ViewModels go through the `AnalyticsTracker` that Koin provides. Actions whose state
only lives in a composable (filters, sheets, links) use `LocalAnalyticsTracker`, which the
navigation host provides with the same tracker (previews and Paparazzi get a no-op one). Turning
off "Share usage data" in Settings > Privacy stops all of it.

## Onboarding funnel

| Step | Event | Parameters |
| --- | --- | --- |
| 1 | `first_open` (automatic) | |
| 2 | `onboarding_started` | `layout`: story / hero |
| 3 | `onboarding_chapter_viewed` | `chapter`: 1 to 4 |
| 4 | `onboarding_story_completed` | |
| 5 | `onboarding_choice` | `choice`: take_photo / explore |
| 6 | `camera_opened` | `source`: welcome / home |
| 7 | `photo_captured` | `category` |
| 8 | `task_created` | see below |

To see it: Firebase console > Analytics > Explorations (opens Google Analytics) > Funnel
exploration. Add the steps above in order, and break down by `chapter` or `choice` to see where
people drop out. The custom parameters show up in reports once they are registered under
Analytics > Custom definitions (event-scoped).

## All events

| Area | Event | Parameters |
| --- | --- | --- |
| Camera | `camera_opened` | `source` |
| | `camera_permission_result` | `status`: granted / denied / permanently_denied |
| | `camera_permission_settings_opened` | |
| | `camera_flash_toggled` | `enabled` |
| | `camera_category_selected` | `category` |
| | `photo_captured` | `category` (or none) |
| | `photo_capture_failed` | |
| | `camera_closed` | |
| New task | `photo_text_read` | `result`: found / nothing / error, `lines`: 0 / 1-5 / 6-20 / 21+, `suggested_category`, `deadline_found`, `suggestion_source`: text / image / none (where the suggested title came from: the photo's text, what the photo shows, or no suggestion) |
| | `task_created` | `category`, `ai_suggested`, `ai_title_kept`, `has_reminder`, `has_notes`, `deadline_suggested` |
| | `task_category_changed` | `category` (picked by hand on the form) |
| | `reminder_set` | `choice`: in_one_hour / this_evening / tomorrow_morning / custom / deadline |
| | `reminder_removed`, `parking_spot_removed` | |
| | `task_title_missing` | |
| | `task_save_failed` | |
| | `task_discarded` | `action`: cancel / retake |
| Tasks | `task_opened` | `source`: home |
| | `task_completed` | `source`: home / details / notification, `saved_to_gallery` |
| | `task_complete_failed` | `reason`: gallery_denied / gallery_failed / failed |
| | `task_deleted`, `task_delete_failed` | |
| | `task_shared` | `category` (the card was handed to the share sheet) |
| Home | `ai_intro_shown` | `trigger`: auto / badge |
| | `ai_intro_dismissed`, `settings_opened` | |
| | `task_filter_changed` | `category`, or `all` when the filter is cleared |
| | `task_layout_changed` | `layout`: cards / wall |
| Sheets | `sheet_opened` | `sheet`: reminder / reminder_date_time / theme / task_completion / task_share |
| Reminders | `notification_permission_result` | `granted` (only when the system prompt was shown) |
| | `reminder_shown` | Android only (iOS shows reminders without the app) |
| | `reminder_done_from_notification` | |
| | `deep_link_opened` | `screen`: task-detail (reminder tap) / camera (shortcut) |
| Settings | `theme_changed` | `mode`: system / light / dark |
| | `notification_settings_opened`, `camera_shortcut_requested`, `about_opened` | |
| | `privacy_policy_opened` | `source`: settings / about |
| | `external_link_opened` | `link`: support / source_code / license / privacy_policy_web, `source`: about / privacy_policy |
| Updates | `force_update_shown`, `force_update_tapped` | |
| | `soft_update_shown`, `soft_update_accepted`, `soft_update_later`, `soft_update_restarted` | |
| Announcements | `announcement_shown`, `announcement_link_opened`, `announcement_dismissed` | `announcement_id`: the Remote Config `announcement_id` |
| Experiments | `experiment_exposure` | `experiment`: Remote Config parameter of the A/B test; `variant`: the value this install got (see `docs/ab-testing.md`) |
| Ratings | `review_prompt_requested` | `completed_tasks`: tasks done so far (the store decides whether the sheet shows) |

## Adding an event

Add a subclass to `AnalyticsEvent` (snake_case name, at most 40 characters), log it from a
ViewModel where possible so a test can check it with `RecordingAnalyticsTracker`, add it to
`AnalyticsEventTest.allEvents`, and list it here.

To watch events live while testing a debug build: `adb shell setprop debug.firebase.analytics.app
com.picmorrow.debug`, then open Firebase console > Analytics > DebugView.

The privacy switches themselves are not logged, since turning off usage data has to stop analytics
at once.

## Crashlytics

Crashes are reported on their own. Errors the app catches and recovers from are reported as
non-fatals through `CrashReporter.recordNonFatal`: saving or completing or deleting a task, reading
photo text, taking a photo, reminders (showing, rescheduling, marking done), the widget, the review
prompt, privacy settings and announcement dismissals. Expected outcomes are left out: a refused
gallery or notification permission, and Remote Config refreshes that fail offline.

Every report carries these custom keys:

| Key | Value |
| --- | --- |
| `screen` | the last screen shown (same names as `screen_view`) |
| `last_event` | the last analytics event logged |
| `version_name`, `version_code`, `build_type` | set at start-up (Android and iOS) |

Each screen change is also left as a breadcrumb log (`screen: home`). Event parameters never go to
Crashlytics. Turning off "Share crash reports" in Settings > Privacy stops all of it.

Release builds upload their R8 mapping file when the real Firebase config is present, so stack
traces are readable.

To check it on a debug build (picmorrow-dev):

```
adb shell am broadcast -a com.picmorrow.debug.TEST_NON_FATAL -p com.picmorrow.debug
adb shell am broadcast -a com.picmorrow.debug.TEST_CRASH -p com.picmorrow.debug
```

Open the app again after the crash so the report uploads, then look in Firebase console >
Crashlytics. On iOS, run with the launch argument `-PicmorrowTestCrash`.
