# Next reminder widget (iOS)

These files are the WidgetKit extension for the home screen widget. They are not part of any
Xcode target yet, because a new extension target has to be created in Xcode. The app side is
already wired: `NextReminderWidgetBridge` (shared module) writes the next reminder into the App
Group `group.com.picmorrow.app`, and `iOSApp.swift` reloads widget timelines when it changes.

One-time setup in Xcode:

1. File > New > Target > Widget Extension. Name it `NextReminderWidget`, untick "Include
   Configuration App Intent" and "Include Live Activity", embed it in `iosApp`.
2. Delete the Swift file Xcode generates and add `NextReminderWidget.swift` from this folder to
   the new target. Set the target's iOS deployment target to 16.0.
3. Signing & Capabilities: add App Groups with `group.com.picmorrow.app` to both the `iosApp`
   target and the `NextReminderWidget` target, then register the group in the Apple Developer
   portal if Xcode doesn't do it for you.
4. Build and run, long-press the home screen and add the "Next reminder" widget.

Until step 3 is done the app still runs: it writes to the group defaults, which simply aren't
shared with anything.
