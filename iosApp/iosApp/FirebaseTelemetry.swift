import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
import FirebasePerformance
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
        PushMessaging.start()

        PicmorrowIos.shared.startWithFirebase(
            analytics: FirebaseAnalyticsTracker(),
            crashReporter: FirebaseCrashReporter(),
            performanceMonitor: FirebasePerformanceMonitor(),
            flagReader: FirebaseRemoteFlagReader(remoteConfig: remoteConfig)
        )
        scheduleTestCrashIfAsked()
    }

    /// Debug builds only: launched with the `-PicmorrowTestCrash` argument (Edit Scheme > Run >
    /// Arguments), the app crashes 5 seconds after start so you can check Crashlytics. Run it without
    /// the debugger attached (stop in Xcode, then open the app from the home screen), then open the
    /// app again so the report is uploaded.
    private static func scheduleTestCrashIfAsked() {
        #if DEBUG
        guard ProcessInfo.processInfo.arguments.contains("-PicmorrowTestCrash") else { return }
        DispatchQueue.main.asyncAfter(deadline: .now() + 5) {
            fatalError("Test crash from a Picmorrow debug build")
        }
        #endif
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

    /// Records the Kotlin type, message and stack, so Crashlytics groups reports by where they came from.
    func recordNonFatal(throwable: KotlinThrowable) {
        let model = ExceptionModel(
            name: PicmorrowIos.shared.throwableTypeName(throwable: throwable),
            reason: throwable.message ?? ""
        )
        model.stackTrace = PicmorrowIos.shared.throwableStackFrames(throwable: throwable)
            .map { StackFrame(symbol: $0, file: "", line: 0) }
        Crashlytics.crashlytics().record(exceptionModel: model)
    }

    /// The current screen, the last event and the like, attached to every later report.
    func setCustomKey(key: String, value: String) {
        Crashlytics.crashlytics().setCustomValue(value, forKey: key)
    }

    func setCollectionEnabled(enabled: Bool) {
        Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(enabled)
    }
}

/// Custom traces for Firebase Performance Monitoring. App start and screen rendering are automatic.
final class FirebasePerformanceMonitor: PerformanceMonitor {
    func createTrace(name: String) -> PerformanceTrace {
        FirebasePerformanceTrace(trace: Performance.sharedInstance().trace(name: name))
    }

    func setCollectionEnabled(enabled: Bool) {
        Performance.sharedInstance().isDataCollectionEnabled = enabled
    }
}

private final class FirebasePerformanceTrace: PerformanceTrace {
    private let trace: Trace?

    init(trace: Trace?) {
        self.trace = trace
    }

    func start() {
        trace?.start()
    }

    func putMetric(name: String, value: Int64) {
        trace?.setValue(value, forMetric: name)
    }

    func putAttribute(name: String, value: String) {
        trace?.setValue(value, forAttribute: name)
    }

    func stop() {
        trace?.stop()
    }
}

/// Reads Remote Config values for the shared FeatureFlags; unknown keys fall back to the in-app default.
final class FirebaseRemoteFlagReader: IosRemoteFlagReader {
    private let remoteConfig: RemoteConfig

    init(remoteConfig: RemoteConfig) {
        self.remoteConfig = remoteConfig
    }

    func boolValue(key: String, defaultValue: Bool) -> Bool {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : value.boolValue
    }

    func longValue(key: String, defaultValue: Int64) -> Int64 {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : value.numberValue.int64Value
    }

    func stringValue(key: String, defaultValue: String) -> String {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : value.stringValue
    }
}
