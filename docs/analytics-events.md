# Analytics events

Every event lives in `shared/.../core/analytics/AnalyticsEvent.kt` and goes to Firebase Analytics
through `AnalyticsTracker` (Android: `FirebaseAnalyticsTracker`, iOS: the Swift tracker in
`iosApp/iosApp/FirebaseTelemetry.swift`). Parameters are fixed words, counts or yes/no. Photo text,
task titles, notes and file paths are never sent.

Firebase also records `first_open`, `session_start`, `user_engagement` and `app_update` by itself.
The navigation host adds a `screen_view` for every screen, named by its route (`welcome`, `home`,
`camera`, `new-photo-task`, `task-detail`, `settings`, `about`, `privacy-policy`).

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
| Reminders | `notification_permission_result` | `granted` (only when the system prompt was shown) |
| | `reminder_shown` | Android only (iOS shows reminders without the app) |
| | `reminder_done_from_notification` | |
| | `deep_link_opened` | `screen`: task-detail (reminder tap) / camera (shortcut) |
| Settings | `theme_changed` | `mode`: system / light / dark |
| | `notification_settings_opened`, `camera_shortcut_requested` | |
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
