import FirebaseMessaging
import Shared
import UIKit

/// Push messages for re-engagement and update news, sent from the Firebase console to the
/// "updates" topic. Runs only when Firebase is configured (see FirebaseTelemetry). Firebase swaps in
/// the APNs token on its own; the app also needs the Push Notifications capability and an APNs key
/// uploaded to Firebase before messages arrive (docs/push-notifications.md).
enum PushMessaging {
    private static let delegate = TopicSubscriber()

    static func start() {
        Messaging.messaging().delegate = delegate
        DispatchQueue.main.async {
            UIApplication.shared.registerForRemoteNotifications()
        }
    }

    /// The in-app route a tapped push message asks for, or nil to just open the app.
    static func route(for userInfo: [AnyHashable: Any]) -> String? {
        let open = userInfo[PushMessages.shared.OpenKey] as? String
        return PushMessages.shared.routeFor(open: open)
    }
}

/// Subscribes to the updates topic once Firebase has a registration token for this install.
private final class TopicSubscriber: NSObject, MessagingDelegate {
    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard fcmToken != nil else { return }
        messaging.subscribe(toTopic: PushMessages.shared.UpdatesTopic)
    }
}
