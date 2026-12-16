import AppTrackingTransparency
import Foundation
import GoogleMobileAds
import Network
import SharedUI
import UIKit

final class IosAdManager: NSObject, IosInterstitialAdLauncher, IosNativeAdLoader, FullScreenContentDelegate {
    static let shared = IosAdManager()

    private let monitor = NWPathMonitor()
    private let monitorQueue = DispatchQueue(label: "zero.friends.gostopcalculator.ads.network")
    private let networkLock = NSLock()
    private var isNetworkConnected: Bool = false

    private let isDisabledByLaunchArg: Bool
    private var hasStartedTrackingOrSdkFlow = false
    private var isStartingSdk = false
    private var isSdkStarted = false

    private var interstitialAd: InterstitialAd?
    private var activeShowingAd: InterstitialAd?
    private var isInterstitialLoading = false
    private var interstitialRetryCount = 0
    private let maxInterstitialRetryCount = 3
    private var interstitialRetryWorkItem: DispatchWorkItem?
    private var showWatchdogWorkItem: DispatchWorkItem?

    private var isShowingAd = false
    private var didPresentCurrentAd = false
    private var activeShowSessionId: UInt64 = 0
    private var pendingInterstitialCompletion: (() -> Void)?
    private var lastAdCooldownMarkedUptime: TimeInterval = 0

    private let cooldownSeconds: TimeInterval = 10.0
    private let showWatchdogSeconds: TimeInterval = 3.0
    private let attPromptDelaySeconds: TimeInterval = 0.8

    private var activeNativeSessions: [UUID: NativeAdLoadSession] = [:]
    private var pendingNativeRequests: [UUID: PendingNativeRequest] = [:]

    #if DEBUG
    private static let testInterstitialAdUnitId = "ca-app-pub-3940256099942544/4411468910"
    private static let testNativeAdUnitId = "ca-app-pub-3940256099942544/3986624511"
    #else
    private static let releaseInterstitialAdUnitId = "ca-app-pub-4169469417741632/2669565670"
    private static let releaseNativeAdUnitIds: [String: String] = [
        "board_in_feed": "ca-app-pub-4169469417741632/6022341532",
        "result_top_in_feed": "ca-app-pub-4169469417741632/6760708130",
        "history_bottom_dock": "ca-app-pub-4169469417741632/3655344289",
        "manual_bottom_dock": "ca-app-pub-4169469417741632/6417238990",
        "rule_log_bottom_dock": "ca-app-pub-4169469417741632/6417238990",
        "selling_list_footer": "ca-app-pub-4169469417741632/5104157322",
        "winner_list_footer": "ca-app-pub-4169469417741632/2477993985",
    ]
    #endif

    private struct PendingNativeRequest {
        let id: UUID
        let placementSlotKey: String
        let onLoaded: (any IosNativeAdHandle) -> Void
        let onFailed: () -> Void
    }

    private override init() {
        #if DEBUG
        self.isDisabledByLaunchArg = ProcessInfo.processInfo.arguments.contains("-DISABLE_ADS")
            || UserDefaults.standard.bool(forKey: "DISABLE_ADS")
        #else
        self.isDisabledByLaunchArg = false
        #endif
        super.init()

        monitor.pathUpdateHandler = { [weak self] path in
            guard let self else { return }
            let connected = (path.status == .satisfied)
            self.networkLock.withLock {
                self.isNetworkConnected = connected
            }
            DispatchQueue.main.async {
                if connected {
                    self.interstitialRetryCount = 0
                    if self.isSdkStarted && self.interstitialAd == nil && !self.isShowingAd {
                        self.preloadInterstitial()
                    }
                } else {
                    self.cancelInterstitialRetry()
                }
            }
        }
        monitor.start(queue: monitorQueue)
    }

    private func isOnline() -> Bool {
        networkLock.withLock {
            isNetworkConnected
        }
    }

    func requestTrackingAndStartIfNeeded() {
        runOnMain { [self] in
            guard !isDisabledByLaunchArg else { return }
            guard !IosAppBridgeKt.isForceUpdateRequired() else { return }
            guard !hasStartedTrackingOrSdkFlow else { return }
            guard UIApplication.shared.applicationState == .active else { return }

            hasStartedTrackingOrSdkFlow = true
            let currentStatus = ATTrackingManager.trackingAuthorizationStatus
            if currentStatus == .notDetermined {
                DispatchQueue.main.asyncAfter(deadline: .now() + attPromptDelaySeconds) { [weak self] in
                    guard let self else { return }
                    guard UIApplication.shared.applicationState == .active,
                          !IosAppBridgeKt.isForceUpdateRequired() else {
                        self.hasStartedTrackingOrSdkFlow = false
                        return
                    }
                    ATTrackingManager.requestTrackingAuthorization { _ in
                        DispatchQueue.main.async {
                            self.startMobileAdsSdk()
                        }
                    }
                }
            } else {
                startMobileAdsSdk()
            }
        }
    }

    private func startMobileAdsSdk() {
        runOnMain { [self] in
            guard !isDisabledByLaunchArg else { return }
            guard !isSdkStarted, !isStartingSdk else { return }
            isStartingSdk = true

            MobileAds.shared.start { [weak self] _ in
                DispatchQueue.main.async {
                    guard let self else { return }
                    self.isStartingSdk = false
                    self.isSdkStarted = true
                    self.preloadInterstitial()
                    self.flushPendingNativeRequests()
                }
            }
        }
    }

    // MARK: - Interstitial Ad

    private func interstitialAdUnitId() -> String {
        #if DEBUG
        return Self.testInterstitialAdUnitId
        #else
        return Self.releaseInterstitialAdUnitId
        #endif
    }

    private func isCooldownActive() -> Bool {
        guard lastAdCooldownMarkedUptime > 0 else { return false }
        let elapsed = ProcessInfo.processInfo.systemUptime - lastAdCooldownMarkedUptime
        return elapsed >= 0 && elapsed < cooldownSeconds
    }

    private func markCooldownNow() {
        lastAdCooldownMarkedUptime = ProcessInfo.processInfo.systemUptime
    }

    private func cancelInterstitialRetry() {
        interstitialRetryWorkItem?.cancel()
        interstitialRetryWorkItem = nil
    }

    func preloadInterstitial() {
        runOnMain { [self] in
            guard !isDisabledByLaunchArg,
                  isSdkStarted,
                  !isInterstitialLoading,
                  interstitialAd == nil,
                  isOnline() else {
                return
            }
            isInterstitialLoading = true
            let adUnitId = interstitialAdUnitId()

            InterstitialAd.load(with: adUnitId, request: Request()) { [weak self] ad, error in
                DispatchQueue.main.async {
                    guard let self else { return }
                    self.isInterstitialLoading = false
                    if let error {
                        #if DEBUG
                        print("[IosAdManager] Interstitial load failed: \(error.localizedDescription)")
                        #endif
                        self.interstitialAd = nil
                        self.scheduleInterstitialRetryIfNeeded()
                        return
                    }
                    self.interstitialRetryCount = 0
                    self.cancelInterstitialRetry()
                    self.interstitialAd = ad
                }
            }
        }
    }

    private func scheduleInterstitialRetryIfNeeded() {
        cancelInterstitialRetry()
        guard interstitialRetryCount < maxInterstitialRetryCount, isOnline() else { return }
        interstitialRetryCount += 1
        let workItem = DispatchWorkItem { [weak self] in
            guard let self else { return }
            if self.interstitialAd == nil && self.isOnline() {
                self.preloadInterstitial()
            }
        }
        interstitialRetryWorkItem = workItem
        DispatchQueue.main.asyncAfter(deadline: .now() + 5.0, execute: workItem)
    }

    func showAd(onCompleted: @escaping () -> Void) {
        runOnMain { [self] in
            guard !isDisabledByLaunchArg,
                  !IosAppBridgeKt.isForceUpdateRequired() else {
                onCompleted()
                return
            }
            #if DEBUG
            guard IosAppBridgeKt.isDebugAdEnabled() else {
                onCompleted()
                return
            }
            #endif

            if isShowingAd {
                return
            }

            if isCooldownActive() {
                onCompleted()
                return
            }

            guard isOnline(),
                  let ad = interstitialAd,
                  let presenterVC = Self.eligiblePresentingViewController() else {
                onCompleted()
                preloadInterstitial()
                return
            }

            activeShowSessionId += 1
            let sessionId = activeShowSessionId
            interstitialAd = nil
            activeShowingAd = ad
            isShowingAd = true
            didPresentCurrentAd = false
            pendingInterstitialCompletion = onCompleted
            ad.fullScreenContentDelegate = self

            showWatchdogWorkItem?.cancel()
            let watchdog = DispatchWorkItem { [weak self] in
                guard let self else { return }
                if self.isShowingAd && self.activeShowSessionId == sessionId && !self.didPresentCurrentAd {
                    self.completeShowingSession(sessionId: sessionId, markCooldown: false)
                }
            }
            showWatchdogWorkItem = watchdog
            DispatchQueue.main.asyncAfter(deadline: .now() + showWatchdogSeconds, execute: watchdog)

            ad.present(from: presenterVC)
        }
    }

    private func completeShowingSession(sessionId: UInt64, markCooldown: Bool) {
        guard isShowingAd, sessionId == activeShowSessionId else { return }

        showWatchdogWorkItem?.cancel()
        showWatchdogWorkItem = nil
        activeShowingAd?.fullScreenContentDelegate = nil
        activeShowingAd = nil
        isShowingAd = false
        didPresentCurrentAd = false
        if markCooldown {
            markCooldownNow()
        }

        let completion = pendingInterstitialCompletion
        pendingInterstitialCompletion = nil
        completion?()

        if isOnline() {
            preloadInterstitial()
        }
    }

    // MARK: - FullScreenContentDelegate

    func adWillPresentFullScreenContent(_ ad: any FullScreenPresentingAd) {
        DispatchQueue.main.async { [weak self] in
            guard let self, self.isShowingAd, ad === self.activeShowingAd else { return }
            self.didPresentCurrentAd = true
            self.showWatchdogWorkItem?.cancel()
            self.showWatchdogWorkItem = nil
        }
    }

    func adDidDismissFullScreenContent(_ ad: any FullScreenPresentingAd) {
        DispatchQueue.main.async { [weak self] in
            guard let self, self.isShowingAd, ad === self.activeShowingAd else { return }
            self.completeShowingSession(sessionId: self.activeShowSessionId, markCooldown: true)
        }
    }

    func ad(_ ad: any FullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: any Error) {
        DispatchQueue.main.async { [weak self] in
            guard let self, self.isShowingAd, ad === self.activeShowingAd else { return }
            #if DEBUG
            print("[IosAdManager] Interstitial present failed: \(error.localizedDescription)")
            #endif
            self.completeShowingSession(sessionId: self.activeShowSessionId, markCooldown: false)
        }
    }

    // MARK: - Native Ads

    private func nativeAdUnitId(for placementSlotKey: String) -> String? {
        #if DEBUG
        return Self.testNativeAdUnitId
        #else
        return Self.releaseNativeAdUnitIds[placementSlotKey]
        #endif
    }

    func loadNativeAd(
        placementSlotKey: String,
        onLoaded: @escaping (any IosNativeAdHandle) -> Void,
        onFailed: @escaping () -> Void
    ) -> () -> Void {
        let requestId = UUID()
        let cancelBlock: () -> Void = { [weak self] in
            DispatchQueue.main.async {
                guard let self else { return }
                self.pendingNativeRequests.removeValue(forKey: requestId)
                if let session = self.activeNativeSessions.removeValue(forKey: requestId) {
                    session.cancel()
                }
            }
        }

        runOnMain { [self] in
            guard !isDisabledByLaunchArg,
                  !IosAppBridgeKt.isForceUpdateRequired(),
                  nativeAdUnitId(for: placementSlotKey) != nil else {
                onFailed()
                return
            }
            #if DEBUG
            guard IosAppBridgeKt.isDebugAdEnabled() else {
                onFailed()
                return
            }
            #endif

            if !isSdkStarted {
                pendingNativeRequests[requestId] = PendingNativeRequest(
                    id: requestId,
                    placementSlotKey: placementSlotKey,
                    onLoaded: onLoaded,
                    onFailed: onFailed
                )
                requestTrackingAndStartIfNeeded()
                return
            }

            startNativeAdLoad(
                requestId: requestId,
                placementSlotKey: placementSlotKey,
                onLoaded: onLoaded,
                onFailed: onFailed
            )
        }

        return cancelBlock
    }

    private func flushPendingNativeRequests() {
        let queued = Array(pendingNativeRequests.values)
        pendingNativeRequests.removeAll()
        for request in queued {
            startNativeAdLoad(
                requestId: request.id,
                placementSlotKey: request.placementSlotKey,
                onLoaded: request.onLoaded,
                onFailed: request.onFailed
            )
        }
    }

    private func startNativeAdLoad(
        requestId: UUID,
        placementSlotKey: String,
        onLoaded: @escaping (any IosNativeAdHandle) -> Void,
        onFailed: @escaping () -> Void
    ) {
        guard !isDisabledByLaunchArg,
              !IosAppBridgeKt.isForceUpdateRequired(),
              let adUnitId = nativeAdUnitId(for: placementSlotKey) else {
            onFailed()
            return
        }
        #if DEBUG
        guard IosAppBridgeKt.isDebugAdEnabled() else {
            onFailed()
            return
        }
        #endif

        let session = NativeAdLoadSession(
            adUnitId: adUnitId,
            rootViewController: Self.activeRootViewController(),
            onComplete: { [weak self] nativeAd in
                self?.activeNativeSessions.removeValue(forKey: requestId)
                if let nativeAd {
                    onLoaded(IosNativeAdHandleImpl(nativeAd: nativeAd))
                } else {
                    onFailed()
                }
            }
        )
        activeNativeSessions[requestId] = session
        session.start()
    }

    // MARK: - Helpers

    private func runOnMain(_ block: @escaping () -> Void) {
        if Thread.isMainThread {
            block()
        } else {
            DispatchQueue.main.async(execute: block)
        }
    }

    private static func activeRootViewController() -> UIViewController? {
        let activeScenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .filter { $0.activationState == .foregroundActive }
        let keyWindow = activeScenes
            .flatMap { $0.windows }
            .first { !$0.isHidden && $0.isKeyWindow }
            ?? activeScenes.flatMap { $0.windows }.first { !$0.isHidden }
        return keyWindow?.rootViewController
    }

    private static func eligiblePresentingViewController() -> UIViewController? {
        guard let rootVC = activeRootViewController() else { return nil }
        guard !hasActivePresentedViewController(from: rootVC) else { return nil }
        return rootVC
    }

    private static func hasActivePresentedViewController(from viewController: UIViewController) -> Bool {
        if let presented = viewController.presentedViewController, !presented.isBeingDismissed {
            return true
        }
        return viewController.children.contains { child in
            hasActivePresentedViewController(from: child)
        }
    }
}

private final class NativeAdLoadSession: NSObject, NativeAdLoaderDelegate {
    private let adUnitId: String
    private weak var rootViewController: UIViewController?
    private var onComplete: ((NativeAd?) -> Void)?
    private var adLoader: AdLoader?
    private var isCancelled = false

    init(
        adUnitId: String,
        rootViewController: UIViewController?,
        onComplete: @escaping (NativeAd?) -> Void
    ) {
        self.adUnitId = adUnitId
        self.rootViewController = rootViewController
        self.onComplete = onComplete
        super.init()
    }

    func start() {
        let adOptions = NativeAdViewAdOptions()
        adOptions.preferredAdChoicesPosition = .topRightCorner

        let loader = AdLoader(
            adUnitID: adUnitId,
            rootViewController: rootViewController,
            adTypes: [.native],
            options: [adOptions]
        )
        loader.delegate = self
        self.adLoader = loader
        loader.load(Request())
    }

    func cancel() {
        isCancelled = true
        onComplete = nil
        adLoader?.delegate = nil
        adLoader = nil
    }

    func adLoader(_ adLoader: AdLoader, didReceive nativeAd: NativeAd) {
        DispatchQueue.main.async { [weak self] in
            guard let self, !self.isCancelled else { return }
            let completion = self.onComplete
            self.onComplete = nil
            self.adLoader = nil
            completion?(nativeAd)
        }
    }

    func adLoader(_ adLoader: AdLoader, didFailToReceiveAdWithError error: any Error) {
        DispatchQueue.main.async { [weak self] in
            guard let self, !self.isCancelled else { return }
            #if DEBUG
            print("[IosAdManager] Native load failed (\(self.adUnitId)): \(error.localizedDescription)")
            #endif
            let completion = self.onComplete
            self.onComplete = nil
            self.adLoader = nil
            completion?(nil)
        }
    }
}

private final class IosNativeAdHandleImpl: NSObject, IosNativeAdHandle {
    private var nativeAd: NativeAd?

    init(nativeAd: NativeAd) {
        self.nativeAd = nativeAd
        super.init()
    }

    func createView() -> UIView {
        let view = GoStopNativeAdUIView()
        if let nativeAd {
            view.bind(nativeAd)
        }
        return view
    }

    func dispose() {
        nativeAd = nil
    }
}

private final class GoStopNativeAdUIView: NativeAdView {
    private let iconImageView = UIImageView()
    private let adBadgeLabel = UILabel()
    private let headlineLabel = UILabel()
    private let subtitleLabel = UILabel()
    private let ctaButton = UIButton(type: .system)
    private let customAdChoicesView = AdChoicesView()

    private let contentStack = UIStackView()
    private let textStack = UIStackView()
    private let topRowStack = UIStackView()
    private let rightActionStack = UIStackView()

    override init(frame: CGRect) {
        super.init(frame: frame)
        setupViews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func setupViews() {
        backgroundColor = .clear
        overrideUserInterfaceStyle = .light

        iconImageView.translatesAutoresizingMaskIntoConstraints = false
        iconImageView.contentMode = .scaleAspectFill
        iconImageView.clipsToBounds = true
        iconImageView.layer.cornerRadius = 10
        iconImageView.backgroundColor = UIColor(red: 1.0, green: 245.0 / 255.0, blue: 245.0 / 255.0, alpha: 1.0)
        NSLayoutConstraint.activate([
            iconImageView.widthAnchor.constraint(equalToConstant: 40),
            iconImageView.heightAnchor.constraint(equalToConstant: 40),
        ])

        adBadgeLabel.text = " AD "
        adBadgeLabel.font = .systemFont(ofSize: 10, weight: .bold)
        adBadgeLabel.textColor = UIColor(red: 82.0 / 255.0, green: 92.0 / 255.0, blue: 104.0 / 255.0, alpha: 1.0)
        adBadgeLabel.backgroundColor = UIColor(red: 241.0 / 255.0, green: 243.0 / 255.0, blue: 245.0 / 255.0, alpha: 1.0)
        adBadgeLabel.layer.cornerRadius = 4
        adBadgeLabel.clipsToBounds = true
        adBadgeLabel.textAlignment = .center
        adBadgeLabel.setContentHuggingPriority(.required, for: .horizontal)
        adBadgeLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
        NSLayoutConstraint.activate([
            adBadgeLabel.heightAnchor.constraint(equalToConstant: 16),
            adBadgeLabel.widthAnchor.constraint(greaterThanOrEqualToConstant: 24),
        ])

        headlineLabel.font = .systemFont(ofSize: 13.5, weight: .bold)
        headlineLabel.textColor = UIColor(red: 25.0 / 255.0, green: 31.0 / 255.0, blue: 40.0 / 255.0, alpha: 1.0)
        headlineLabel.numberOfLines = 1
        headlineLabel.lineBreakMode = .byTruncatingTail
        headlineLabel.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)

        topRowStack.axis = .horizontal
        topRowStack.alignment = .center
        topRowStack.spacing = 6
        topRowStack.addArrangedSubview(adBadgeLabel)
        topRowStack.addArrangedSubview(headlineLabel)

        subtitleLabel.font = .systemFont(ofSize: 11.5, weight: .regular)
        subtitleLabel.textColor = UIColor(red: 82.0 / 255.0, green: 92.0 / 255.0, blue: 104.0 / 255.0, alpha: 1.0)
        subtitleLabel.numberOfLines = 1
        subtitleLabel.lineBreakMode = .byTruncatingTail

        textStack.axis = .vertical
        textStack.alignment = .fill
        textStack.spacing = 2
        textStack.addArrangedSubview(topRowStack)
        textStack.addArrangedSubview(subtitleLabel)
        textStack.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)

        customAdChoicesView.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            customAdChoicesView.widthAnchor.constraint(greaterThanOrEqualToConstant: 16),
            customAdChoicesView.heightAnchor.constraint(greaterThanOrEqualToConstant: 16),
        ])

        var ctaConfig = UIButton.Configuration.filled()
        ctaConfig.baseBackgroundColor = UIColor(red: 1.0, green: 241.0 / 255.0, blue: 241.0 / 255.0, alpha: 1.0)
        ctaConfig.baseForegroundColor = UIColor(red: 240.0 / 255.0, green: 68.0 / 255.0, blue: 82.0 / 255.0, alpha: 1.0)
        ctaConfig.contentInsets = NSDirectionalEdgeInsets(top: 6, leading: 12, bottom: 6, trailing: 12)
        ctaConfig.cornerStyle = .capsule
        ctaConfig.titleLineBreakMode = .byTruncatingTail
        ctaConfig.titleTextAttributesTransformer = UIConfigurationTextAttributesTransformer { incoming in
            var outgoing = incoming
            outgoing.font = .systemFont(ofSize: 12, weight: .bold)
            return outgoing
        }
        ctaButton.configuration = ctaConfig
        ctaButton.layer.borderWidth = 1
        ctaButton.layer.borderColor = UIColor(red: 1.0, green: 214.0 / 255.0, blue: 217.0 / 255.0, alpha: 1.0).cgColor
        ctaButton.layer.cornerRadius = 17
        ctaButton.clipsToBounds = true
        ctaButton.isUserInteractionEnabled = false
        ctaButton.setContentHuggingPriority(.required, for: .horizontal)
        ctaButton.setContentCompressionResistancePriority(.required, for: .horizontal)
        NSLayoutConstraint.activate([
            ctaButton.heightAnchor.constraint(greaterThanOrEqualToConstant: 32),
            ctaButton.widthAnchor.constraint(lessThanOrEqualToConstant: 116),
        ])

        rightActionStack.axis = .vertical
        rightActionStack.alignment = .trailing
        rightActionStack.spacing = 4
        rightActionStack.addArrangedSubview(customAdChoicesView)
        rightActionStack.addArrangedSubview(ctaButton)
        rightActionStack.setContentHuggingPriority(.required, for: .horizontal)
        rightActionStack.setContentCompressionResistancePriority(.required, for: .horizontal)

        contentStack.translatesAutoresizingMaskIntoConstraints = false
        contentStack.axis = .horizontal
        contentStack.alignment = .center
        contentStack.spacing = 10
        contentStack.addArrangedSubview(iconImageView)
        contentStack.addArrangedSubview(textStack)
        contentStack.addArrangedSubview(rightActionStack)

        addSubview(contentStack)
        NSLayoutConstraint.activate([
            contentStack.topAnchor.constraint(equalTo: topAnchor, constant: 8),
            contentStack.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -10),
            contentStack.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 12),
            contentStack.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -12),
        ])

        self.iconView = iconImageView
        self.headlineView = headlineLabel
        self.callToActionView = ctaButton
        self.adChoicesView = customAdChoicesView
    }

    func bind(_ nativeAd: NativeAd) {
        if let iconImage = nativeAd.icon?.image {
            iconImageView.image = iconImage
            iconImageView.isHidden = false
            self.iconView = iconImageView
        } else {
            iconImageView.image = nil
            iconImageView.isHidden = true
            self.iconView = nil
        }

        headlineLabel.text = nativeAd.headline ?? ""
        self.headlineView = headlineLabel

        let bodyText = nativeAd.body?.trimmingCharacters(in: .whitespacesAndNewlines)
        let advertiserText = nativeAd.advertiser?.trimmingCharacters(in: .whitespacesAndNewlines)
        if let bodyText, !bodyText.isEmpty {
            subtitleLabel.text = bodyText
            subtitleLabel.isHidden = false
            self.bodyView = subtitleLabel
            self.advertiserView = nil
        } else if let advertiserText, !advertiserText.isEmpty {
            subtitleLabel.text = advertiserText
            subtitleLabel.isHidden = false
            self.bodyView = nil
            self.advertiserView = subtitleLabel
        } else {
            subtitleLabel.text = ""
            subtitleLabel.isHidden = true
            self.bodyView = nil
            self.advertiserView = nil
        }

        let ctaText = nativeAd.callToAction?.trimmingCharacters(in: .whitespacesAndNewlines)
        var updatedConfig = ctaButton.configuration
        if let ctaText, !ctaText.isEmpty {
            updatedConfig?.title = ctaText
            ctaButton.configuration = updatedConfig
            ctaButton.isHidden = false
            self.callToActionView = ctaButton
        } else {
            updatedConfig?.title = nil
            ctaButton.configuration = updatedConfig
            ctaButton.isHidden = true
            self.callToActionView = nil
        }

        self.adChoicesView = customAdChoicesView
        self.nativeAd = nativeAd
    }
}
