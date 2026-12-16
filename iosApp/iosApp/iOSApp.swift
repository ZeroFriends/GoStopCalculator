import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
import FirebaseRemoteConfig
import Network
import SharedUI
import StoreKit
import SwiftUI
import UIKit

@main
struct iOSApp: App {
    init() {
        if FirebaseApp.app() == nil,
           Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil {
            FirebaseApp.configure()
            #if DEBUG
            Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(false)
            #else
            Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(true)
            #endif
        }
        #if DEBUG
        IosAppBridgeKt.setDebugBuild(isDebug: true)
        if ProcessInfo.processInfo.arguments.contains("-ENABLE_DEBUG_ADS") {
            IosAppBridgeKt.setDebugAdEnabled(enabled: true)
        } else if ProcessInfo.processInfo.arguments.contains("-DISABLE_ADS") {
            IosAppBridgeKt.setDebugAdEnabled(enabled: false)
        }
        #else
        IosAppBridgeKt.setDebugBuild(isDebug: false)
        #endif
        IosAppBridgeKt.installInAppReviewLauncher(launcher: IosInAppReviewLauncher.shared)
        IosAppBridgeKt.installForceUpdateGateway(gateway: IosForceUpdateGateway.shared)
        IosAppBridgeKt.installAnalyticsTracker(tracker: IosFirebaseAnalyticsTracker.shared)
        IosAppBridgeKt.installInterstitialAdLauncher(launcher: IosAdManager.shared)
        IosAppBridgeKt.installNativeAdLoader(loader: IosAdManager.shared)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

private final class IosFirebaseAnalyticsTracker: NSObject, AnalyticsTracker {
    static let shared = IosFirebaseAnalyticsTracker()

    func logScreenView(screenName: String, screenClass: String) {
        guard FirebaseApp.app() != nil else { return }
        Analytics.logEvent(
            AnalyticsEventScreenView,
            parameters: [
                AnalyticsParameterScreenName: screenName,
                AnalyticsParameterScreenClass: screenClass,
            ]
        )
        #if DEBUG
        print("[Analytics] screen_view name=\(screenName), class=\(screenClass)")
        #endif
    }
}

private final class IosForceUpdateGateway: NSObject, ForceUpdateGateway {
    static let shared = IosForceUpdateGateway()

    private let lock = NSLock()
    private let isDisabledByArg: Bool
    private var configuredRemoteConfig: RemoteConfig?

    private override init() {
        #if DEBUG
        self.isDisabledByArg = ProcessInfo.processInfo.arguments.contains("-DISABLE_FORCE_UPDATE")
            || UserDefaults.standard.bool(forKey: "DISABLE_FORCE_UPDATE")
        #else
        self.isDisabledByArg = false
        #endif
        super.init()
    }

    func currentBuildNumber() -> Int64 {
        let raw = (Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        guard let parsed = Int64(raw), parsed > 0 else {
            return Int64.max
        }
        return parsed
    }

    func isDisabledForTesting() -> Bool {
        isDisabledByArg
    }

    func getActivatedConfig() -> ForceUpdateConfig? {
        guard let config = resolveRemoteConfig() else { return nil }
        let minBuild = max(0, config.configValue(forKey: "ios_min_build_number").numberValue.int64Value)
        let rawStoreId = config.configValue(forKey: "ios_app_store_id").stringValue
        let storeUrl = Self.validatedStoreUrl(from: rawStoreId)
        return ForceUpdateConfig(minRequiredBuild: minBuild, storeUrl: storeUrl)
    }

    private static func validatedStoreUrl(from raw: String) -> String {
        var normalized = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !normalized.isEmpty else { return "" }
        if normalized.lowercased().hasPrefix("id") {
            normalized = String(normalized.dropFirst(2))
        }
        let isAsciiDigitsOnly = !normalized.isEmpty &&
            normalized.unicodeScalars.allSatisfy { $0.value >= 48 && $0.value <= 57 }
        guard isAsciiDigitsOnly else { return "" }
        let candidate = "itms-apps://apps.apple.com/app/id\(normalized)"
        guard URL(string: candidate) != nil else { return "" }
        return candidate
    }

    func fetchConfig(forceRefresh: Bool, onComplete: @escaping (ForceUpdateConfig?) -> Void) {
        let completionLock = NSLock()
        var completed = false
        func finish(_ config: ForceUpdateConfig?) {
            let shouldInvoke = completionLock.withLock {
                if completed { return false }
                completed = true
                return true
            }
            if shouldInvoke {
                onComplete(config)
            }
        }

        guard let config = resolveRemoteConfig() else {
            finish(nil)
            return
        }

        let isDebugBuild: Bool = {
            #if DEBUG
            return true
            #else
            return false
            #endif
        }()

        if forceRefresh && !isDebugBuild {
            config.fetch(withExpirationDuration: 60) { [weak self] status, error in
                guard let self else {
                    finish(nil)
                    return
                }
                if let error {
                    self.logDebug(message: "[ForceUpdate] fetch(60) failed: \(error.localizedDescription)")
                    finish(nil)
                    return
                }
                guard status == .success else {
                    finish(nil)
                    return
                }
                config.activate { [weak self] _, activateError in
                    guard let self else {
                        finish(nil)
                        return
                    }
                    if let activateError {
                        self.logDebug(message: "[ForceUpdate] activate failed: \(activateError.localizedDescription)")
                        finish(nil)
                        return
                    }
                    finish(self.getActivatedConfig())
                }
            }
        } else {
            config.fetchAndActivate { [weak self] status, error in
                guard let self else {
                    finish(nil)
                    return
                }
                if let error {
                    self.logDebug(message: "[ForceUpdate] fetchAndActivate failed: \(error.localizedDescription)")
                    finish(nil)
                    return
                }
                if status == .successFetchedFromRemote || status == .successUsingPreFetchedData {
                    finish(self.getActivatedConfig())
                } else {
                    finish(nil)
                }
            }
        }
    }

    func openStore(storeUrl: String) -> Bool {
        let trimmed = storeUrl.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let primaryUrl = URL(string: trimmed),
              let scheme = primaryUrl.scheme?.lowercased(),
              (scheme == "itms-apps" || scheme == "https"),
              primaryUrl.host?.lowercased() == "apps.apple.com" else {
            return false
        }
        let fallbackUrl: URL? = if scheme == "itms-apps" {
            URL(string: "https://" + String(trimmed.dropFirst("itms-apps://".count)))
        } else {
            nil
        }
        let openBlock: @MainActor () -> Void = {
            UIApplication.shared.open(primaryUrl, options: [:]) { success in
                if !success, let fallbackUrl {
                    UIApplication.shared.open(fallbackUrl, options: [:], completionHandler: nil)
                }
            }
        }
        if Thread.isMainThread {
            MainActor.assumeIsolated {
                openBlock()
            }
        } else {
            DispatchQueue.main.async {
                openBlock()
            }
        }
        return true
    }

    func logDebug(message: String) {
        #if DEBUG
        print(message)
        #endif
    }

    private func resolveRemoteConfig() -> RemoteConfig? {
        guard FirebaseApp.app() != nil else { return nil }
        return lock.withLock {
            if let existing = configuredRemoteConfig {
                return existing
            }
            let config = RemoteConfig.remoteConfig()
            let settings = RemoteConfigSettings()
            #if DEBUG
            settings.minimumFetchInterval = 0
            #else
            settings.minimumFetchInterval = 3600
            #endif
            settings.fetchTimeout = 5
            config.configSettings = settings
            config.setDefaults([
                "ios_min_build_number": NSNumber(value: 0),
                "ios_app_store_id": "" as NSString,
            ])
            configuredRemoteConfig = config
            return config
        }
    }
}

private final class IosInAppReviewLauncher: NSObject, InAppReviewLauncher {
    static let shared = IosInAppReviewLauncher()

    private let monitor = NWPathMonitor()
    private let monitorQueue = DispatchQueue(label: "zero.friends.gostopcalculator.review.network")
    private let lock = NSLock()
    private let isDisabledByLaunchArg: Bool
    private var isNetworkConnected: Bool = false

    private override init() {
        self.isDisabledByLaunchArg = ProcessInfo.processInfo.arguments.contains("-DISABLE_IN_APP_REVIEW")
            || UserDefaults.standard.bool(forKey: "DISABLE_IN_APP_REVIEW")
        super.init()
        monitor.pathUpdateHandler = { [weak self] path in
            guard let self else { return }
            self.lock.withLock {
                self.isNetworkConnected = (path.status == .satisfied)
            }
        }
        monitor.start(queue: monitorQueue)
    }

    func isOnline() -> Bool {
        lock.withLock {
            isNetworkConnected
        }
    }

    func canRequestReviewNow() -> Bool {
        guard !isDisabledByLaunchArg,
              !IosAppBridgeKt.isForceUpdateRequired(),
              Thread.isMainThread else {
            return false
        }
        return MainActor.assumeIsolated {
            Self.isForegroundEligible()
        }
    }

    func launchReview(token: InAppReviewRequestToken, onComplete: @escaping (KotlinBoolean) -> Void) {
        let executeOnMain: @MainActor () -> Void = { [self] in
            guard !token.isCancelled(),
                  !isDisabledByLaunchArg,
                  !IosAppBridgeKt.isForceUpdateRequired(),
                  isOnline(),
                  let scene = Self.activeWindowScene(),
                  !Self.hasPresentedModal(in: scene) else {
                onComplete(KotlinBoolean(value: false))
                return
            }
            AppStore.requestReview(in: scene)
            onComplete(KotlinBoolean(value: true))
        }

        if Thread.isMainThread {
            MainActor.assumeIsolated {
                executeOnMain()
            }
        } else {
            DispatchQueue.main.async {
                executeOnMain()
            }
        }
    }

    func logDebug(message: String) {
        #if DEBUG
        print(message)
        #endif
    }

    @MainActor
    private static func isForegroundEligible() -> Bool {
        guard let scene = activeWindowScene() else { return false }
        return !hasPresentedModal(in: scene)
    }

    @MainActor
    private static func activeWindowScene() -> UIWindowScene? {
        let activeScenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .filter { $0.activationState == .foregroundActive }
        return activeScenes.first { scene in
            scene.windows.contains { !$0.isHidden && $0.isKeyWindow }
        } ?? activeScenes.first
    }

    @MainActor
    private static func hasPresentedModal(in scene: UIWindowScene) -> Bool {
        let visibleWindows = scene.windows.filter { !$0.isHidden }
        return visibleWindows.contains { window in
            guard let rootVC = window.rootViewController else { return false }
            return hasActivePresentedViewController(from: rootVC)
        }
    }

    @MainActor
    private static func hasActivePresentedViewController(from viewController: UIViewController) -> Bool {
        if let presented = viewController.presentedViewController, !presented.isBeingDismissed {
            return true
        }
        return viewController.children.contains { child in
            hasActivePresentedViewController(from: child)
        }
    }
}
