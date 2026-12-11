import Shared
import SwiftUI
import UserNotifications
import WidgetKit

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    init() {
        // Firebase first (when its plist is in the build), then the shared app's dependency graph.
        FirebaseTelemetry.start()
        // Keep the home screen widget's next reminder current (does nothing until the widget is added).
        NextReminderWidgetBridge.shared.start { WidgetCenter.shared.reloadAllTimelines() }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    // Show reminders as banners even while Picmorrow is open.
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound])
    }

    // "Mark as done" completes the task in the background; a tap on a reminder opens that task, and a
    // tap on a push message opens the screen it names.
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let userInfo = response.notification.request.content.userInfo
        if response.actionIdentifier == PicmorrowIos.shared.completeTaskActionId,
           let taskIdText = userInfo[PicmorrowIos.shared.notificationTaskIdKey] as? String,
           let taskId = Int64(taskIdText) {
            PicmorrowIos.shared.completeTask(taskId: taskId, onDone: { completionHandler() })
            return
        }
        // A reminder carries its own route; a push message may name a screen in its "open" data.
        if let route = userInfo[PicmorrowIos.shared.notificationRouteKey] as? String
            ?? PushMessaging.route(for: userInfo) {
            PicmorrowIos.shared.openRoute(route: route)
        }
        completionHandler()
    }
}
