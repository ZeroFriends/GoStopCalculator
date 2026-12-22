import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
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
        IosAppBridgeKt.installInAppReviewLauncher(launcher: IosInAppReviewLauncher.shared)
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

private final class IosInAppReviewLauncher: NSObject, InAppReviewLauncher {
    static let shared = IosInAppReviewLauncher()

    private let monitor = NWPathMonitor()
    private let monitorQueue = DispatchQueue(label: "zero.friends.gostopcalculator.review.network")
    private let lock = NSLock()
    #if DEBUG
    private let isDisabledByLaunchArg: Bool
    #endif
    private var isNetworkConnected: Bool = false

    private override init() {
        #if DEBUG
        self.isDisabledByLaunchArg = ProcessInfo.processInfo.arguments.contains("-DISABLE_IN_APP_REVIEW")
            || UserDefaults.standard.bool(forKey: "DISABLE_IN_APP_REVIEW")
        #endif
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
        #if DEBUG
        guard !isDisabledByLaunchArg else { return false }
        #endif
        guard Thread.isMainThread else {
            return false
        }
        return MainActor.assumeIsolated {
            Self.isForegroundEligible()
        }
    }

    func launchReview(token: InAppReviewRequestToken, onComplete: @escaping (KotlinBoolean) -> Void) {
        let executeOnMain: @MainActor () -> Void = { [self] in
            #if DEBUG
            if isDisabledByLaunchArg {
                onComplete(KotlinBoolean(value: false))
                return
            }
            #endif
            guard !token.isCancelled(),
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
