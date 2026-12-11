# Privacy answers for the stores

What Picmorrow sends, and how to answer Google Play's **Data safety** form and Apple's **App
Privacy** questions. Keep this in step with `docs/privacy-policy.html`, the in-app privacy page
(`privacy_*` strings) and `docs/analytics-events.md`.

## What leaves the device

| SDK | What it sends | Turned off by |
| --- | --- | --- |
| Firebase Analytics | Events and screen views (`docs/analytics-events.md`), app-instance ID, device model, OS, app version, language, coarse location from a masked IP | Settings > Privacy > Share usage statistics |
| Firebase Performance Monitoring | App start and screen render times, our `photo_text_read` trace, device metadata, country from IP | Settings > Privacy > Share usage statistics |
| Firebase Crashlytics | Stack traces, app state, device metadata, Crashlytics installation UUID | Settings > Privacy > Send crash reports |
| Firebase Remote Config + Installations | Firebase installation ID, country, language, time zone, OS and app version | Not switchable (needed for required updates) |
| Firebase Cloud Messaging | FCM registration token and the "updates" topic subscription, so update news can reach the device | The "Updates and news" notification channel (Android) or Picmorrow's notification setting (iOS) |
| Play In-App Updates (Android) | Asks Google Play whether a newer version exists | Not switchable |

Never sent: photos, text read from photos, what the app recognised in photos, task titles, notes, file paths, reminder times, the
advertising ID (Android: `google_analytics_adid_collection_enabled=false` and the `AD_ID`
permission removed; iOS: `FirebaseAnalyticsCore`, which has no IDFA support), or anything tied to a
name or email. Picmorrow has no accounts.

## Google Play: Data safety form

- **Does your app collect or share any of the required user data types?** Yes.
- **Is all of the user data collected by your app encrypted in transit?** Yes (Firebase uses TLS).
- **Do you provide a way for users to request that their data is deleted?** No. There is no
  account, and the data is not tied to a person. Users can stop collection in Settings.
- **Data types** (all *Collected*, *not Shared*: Google processes it as a service provider; *not
  processed ephemerally*; *Users can choose whether this data is collected*: yes, through the
  Settings switches):

| Category | Data type | Purposes |
| --- | --- | --- |
| Location | Approximate location | Analytics |
| App activity | App interactions | Analytics |
| App info and performance | Crash logs | Analytics |
| App info and performance | Diagnostics | Analytics |
| Device or other IDs | Device or other IDs | Analytics, App functionality |

Leave everything else (personal info, photos and videos, files, messages, contacts, calendar,
financial info, health, web history) unchecked. Photos never leave the device, and on-device text
reading does not count as collection.

## Apple: App Privacy

- **Do you or your third-party partners collect data from this app?** Yes.
- **Used to track you:** none. Picmorrow does not track across apps or use IDFA (no App Tracking
  Transparency prompt is needed).
- **Data not linked to you**, all for the purpose *Analytics* (Remote Config also *App
  Functionality*):
  - Usage Data: Product Interaction
  - Diagnostics: Crash Data, Performance Data, Other Diagnostic Data
  - Identifiers: Device ID (Firebase installation / app-instance ID)
  - Location: Coarse Location

## Console settings to match the policy

- Google Analytics > Admin > Data collection and modification > Data retention: set event data
  retention to 14 months or less (the policy says "up to 14 months").
- Keep Google Signals and Google Ads linking off. Turning either on adds advertising use and
  would need this document and the policy updated.
- Crashlytics keeps crash reports for 90 days, which matches the policy.

Sources: [Firebase Play data disclosure](https://firebase.google.com/docs/android/play-data-disclosure),
[Google Analytics Play data disclosure](https://support.google.com/analytics/answer/11582702).
