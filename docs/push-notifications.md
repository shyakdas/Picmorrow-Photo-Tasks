# Push notifications

Picmorrow uses Firebase Cloud Messaging (FCM) for re-engagement and update news. Every install
subscribes to the topic `updates`; there are no per-user messages and no server of our own.

## Sending a message

1. Firebase console > the project (picmorrow-prod for store builds, picmorrow-dev for debug builds) >
   **Messaging** > **New campaign** > **Notifications**.
2. Write the title and text. Target: **Topic** `updates`.
3. Optional: under **Additional options > Custom data**, add the key `open` to choose the screen a tap
   opens. Accepted values are `camera` and `settings`; anything else, or no key, opens the app on its
   usual first screen. The list lives in `PushMessages.kt`.

Android shows messages that arrive in the background on the **Updates and news** channel, so people can
switch them off without losing task reminders. Messages that arrive while the app is open are shown by
`PicmorrowMessagingService` on the same channel. Both platforms need the notification permission the
app already asks for reminders.

## One-time setup

### Android

Nothing beyond the real `google-services.json` files CI already uses. Builds with the placeholder
config turn messaging's auto-init off in the manifest and never request a token.

### iOS

1. Apple Developer > Certificates, Identifiers & Profiles > **Keys**: create a key with **Apple Push
   Notifications service (APNs)** and download the `.p8` file.
2. Firebase console > Project settings > **Cloud Messaging** > Apple app configuration: upload the key
   with its Key ID and your Team ID. Do this for both the dev and prod projects.
3. Xcode > iosApp target > **Signing & Capabilities** > **+ Capability** > **Push Notifications**. Xcode
   adds the `aps-environment` entitlement; commit the entitlements file and the project change.
4. Optional: also add **Background Modes > Remote notifications** if you later want silent pushes.

Without these steps the iOS app builds and runs as before; it just never receives a push.
