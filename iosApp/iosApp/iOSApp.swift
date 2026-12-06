import Network
import SharedUI
import StoreKit
import SwiftUI
import UIKit

@main
struct iOSApp: App {
    init() {
        IosAppBridgeKt.installInAppReviewLauncher(launcher: IosInAppReviewLauncher.shared)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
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
        guard !isDisabledByLaunchArg, Thread.isMainThread else {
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
