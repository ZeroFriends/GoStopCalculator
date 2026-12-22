package zero.friends.gostopcalculator

import zero.friends.gostopcalculator.ads.IosInterstitialAdLauncher
import zero.friends.gostopcalculator.ads.IosInterstitialAdLauncherRegistry
import zero.friends.gostopcalculator.ads.IosNativeAdLoader
import zero.friends.gostopcalculator.ads.IosNativeAdSlotProvider
import zero.friends.gostopcalculator.ui.ads.NativeAdSlotProviderRegistry
import zero.friends.gostopcalculator.util.analytics.AnalyticsTracker
import zero.friends.gostopcalculator.util.analytics.AnalyticsTrackerRegistry
import zero.friends.gostopcalculator.util.review.InAppReviewLauncher
import zero.friends.gostopcalculator.util.review.InAppReviewLauncherRegistry

@Suppress("unused")
fun installInAppReviewLauncher(launcher: InAppReviewLauncher) {
    InAppReviewLauncherRegistry.install(launcher)
}

@Suppress("unused")
fun clearPendingReviewTriggers() {
    sharedAppComponent.inAppReviewCoordinator.clearPendingReviewTriggers()
}

@Suppress("unused")
fun installAnalyticsTracker(tracker: AnalyticsTracker) {
    AnalyticsTrackerRegistry.install(tracker)
}

@Suppress("unused")
fun installInterstitialAdLauncher(launcher: IosInterstitialAdLauncher) {
    IosInterstitialAdLauncherRegistry.install(launcher)
}

@Suppress("unused")
fun installNativeAdLoader(loader: IosNativeAdLoader) {
    NativeAdSlotProviderRegistry.install(IosNativeAdSlotProvider(loader))
}
