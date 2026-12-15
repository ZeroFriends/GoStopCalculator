package zero.friends.gostopcalculator

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import zero.friends.domain.usecase.calculate.audit.CalculationAuditReporter
import zero.friends.domain.usecase.calculate.audit.CalculationAuditReporterRegistry
import zero.friends.gostopcalculator.util.analytics.AnalyticsTracker
import zero.friends.gostopcalculator.util.analytics.AnalyticsTrackerRegistry
import zero.friends.gostopcalculator.util.review.InAppReviewLauncher
import zero.friends.gostopcalculator.util.review.InAppReviewLauncherRegistry
import zero.friends.gostopcalculator.util.update.ForceUpdateGateway
import zero.friends.gostopcalculator.util.update.ForceUpdateGatewayRegistry

/**
 * iOS 앱(Swift)에서 KMP 공유 컴포넌트와 연동할 때 사용하는 브리지 함수 모음.
 * 앱 시작 시 `installInAppReviewLauncher`, `installForceUpdateGateway`를 등록한다.
 */
object IosAppBridge

private val iosUpdateBridgeScope = CoroutineScope(
    SupervisorJob() +
        Dispatchers.Main.immediate +
        CoroutineExceptionHandler { _, error ->
            ForceUpdateGatewayRegistry.current().logDebug("[ForceUpdate] iOS bridge error: ${error.message}")
        }
)

fun installCalculationAuditReporter(reporter: CalculationAuditReporter) {
    CalculationAuditReporterRegistry.install(reporter)
}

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
