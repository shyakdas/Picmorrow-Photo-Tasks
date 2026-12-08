import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
import FirebaseRemoteConfig
import Foundation
import Shared

/// Starts Firebase when the build carries a GoogleService-Info.plist (copied per configuration from
/// iosApp/Firebase/<Debug|Release>/). Debug builds report to picmorrow-dev, Release to picmorrow-prod.
/// Without the plist (CI, fresh clones) the app runs with no-op analytics.
enum FirebaseTelemetry {
    /// Remote Config refetch interval: every launch in Debug, twice a day in Release.
    #if DEBUG
    private static let minimumFetchInterval: TimeInterval = 0
    #else
    private static let minimumFetchInterval: TimeInterval = 12 * 60 * 60
    #endif

    static func start() {
        guard Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil else {
            PicmorrowIos.shared.start()
            return
        }
        FirebaseApp.configure()

        let remoteConfig = RemoteConfig.remoteConfig()
        let settings = RemoteConfigSettings()
        settings.minimumFetchInterval = minimumFetchInterval
        remoteConfig.configSettings = settings
        remoteConfig.fetchAndActivate { _, _ in }

        PicmorrowIos.shared.startWithFirebase(
            analytics: FirebaseAnalyticsTracker(),
            crashReporter: FirebaseCrashReporter(),
            flagReader: FirebaseRemoteFlagReader(remoteConfig: remoteConfig)
        )
    }
}

/// Sends the shared app's events and screen views to Firebase Analytics.
final class FirebaseAnalyticsTracker: AnalyticsTracker {
    func logEvent(event: AnalyticsEvent) {
        Analytics.logEvent(event.name, parameters: event.params)
    }

    func logScreen(screenName: String) {
        Analytics.logEvent(
            AnalyticsEventScreenView,
            parameters: [AnalyticsParameterScreenName: screenName, AnalyticsParameterScreenClass: screenName]
        )
    }

    func setCollectionEnabled(enabled: Bool) {
        Analytics.setAnalyticsCollectionEnabled(enabled)
    }
}

/// Sends breadcrumbs and caught Kotlin errors to Crashlytics. Crashes are captured on their own.
final class FirebaseCrashReporter: CrashReporter {
    func log(message: String) {
        Crashlytics.crashlytics().log(message)
    }

    func recordNonFatal(throwable: KotlinThrowable) {
        let error = NSError(
            domain: "com.picmorrow.kotlin",
            code: 0,
            userInfo: [NSLocalizedDescriptionKey: throwable.message ?? String(describing: throwable)]
        )
        Crashlytics.crashlytics().record(error: error)
    }

    func setCollectionEnabled(enabled: Bool) {
        Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(enabled)
    }
}

/// Reads Remote Config booleans for the shared FeatureFlags; unknown keys fall back to the in-app default.
final class FirebaseRemoteFlagReader: IosRemoteFlagReader {
    private let remoteConfig: RemoteConfig

    init(remoteConfig: RemoteConfig) {
        self.remoteConfig = remoteConfig
    }

    func boolValue(key: String, defaultValue: Bool) -> Bool {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : value.boolValue
    }
}
