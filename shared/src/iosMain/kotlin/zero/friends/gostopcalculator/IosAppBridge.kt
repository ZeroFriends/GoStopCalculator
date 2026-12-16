package zero.friends.gostopcalculator

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import zero.friends.gostopcalculator.ads.IosInterstitialAdLauncher
import zero.friends.gostopcalculator.ads.IosInterstitialAdLauncherRegistry
import zero.friends.gostopcalculator.ads.IosNativeAdLoader
import zero.friends.gostopcalculator.ads.IosNativeAdSlotProvider
import zero.friends.gostopcalculator.ui.ads.NativeAdSlotProviderRegistry
import zero.friends.gostopcalculator.util.GoogleAdmob
import zero.friends.gostopcalculator.util.analytics.AnalyticsTracker
import zero.friends.gostopcalculator.util.analytics.AnalyticsTrackerRegistry
import zero.friends.gostopcalculator.util.review.InAppReviewLauncher
import zero.friends.gostopcalculator.util.review.InAppReviewLauncherRegistry
import zero.friends.gostopcalculator.util.update.ForceUpdateGateway
import zero.friends.gostopcalculator.util.update.ForceUpdateGatewayRegistry

internal var isIosDebugBuild: Boolean = false

private val iosUpdateBridgeScope = CoroutineScope(
    SupervisorJob() +
        Dispatchers.Main.immediate +
        CoroutineExceptionHandler { _, error ->
            ForceUpdateGatewayRegistry.current().logDebug("[ForceUpdate] iOS bridge error: ${error.message}")
        }
)

@Suppress("unused")
fun installInAppReviewLauncher(launcher: InAppReviewLauncher) {
    InAppReviewLauncherRegistry.install(launcher)
}

@Suppress("unused")
fun clearPendingReviewTriggers() {
    sharedAppComponent.inAppReviewCoordinator.clearPendingReviewTriggers()
}

@Suppress("unused")
fun installForceUpdateGateway(gateway: ForceUpdateGateway) {
    ForceUpdateGatewayRegistry.install(gateway)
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

@Suppress("unused")
fun setDebugBuild(isDebug: Boolean) {
    isIosDebugBuild = isDebug
}

@Suppress("unused")
fun isDebugAdEnabled(): Boolean = GoogleAdmob.isDebugAdEnabled

@Suppress("unused")
fun setDebugAdEnabled(enabled: Boolean) {
    GoogleAdmob.isDebugAdEnabled = enabled
}

@Suppress("unused")
fun checkForForceUpdate() {
    iosUpdateBridgeScope.launch {
        sharedAppComponent.forceUpdateCoordinator.checkForUpdate()
    }
}

@Suppress("unused")
fun isForceUpdateRequired(): Boolean =
    sharedAppComponent.forceUpdateCoordinator.uiState.value.isUpdateRequired

@Suppress("unused")
fun observeForceUpdateRequired(onChanged: (Boolean) -> Unit): () -> Unit {
    val job = iosUpdateBridgeScope.launch {
        sharedAppComponent.forceUpdateCoordinator.uiState
            .map { it.isUpdateRequired }
            .distinctUntilChanged()
            .collect { required ->
                onChanged(required)
            }
    }
    return { job.cancel() }
}
