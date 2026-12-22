package zero.friends.gostopcalculator.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import zero.friends.gostopcalculator.di.AppComponent
import zero.friends.gostopcalculator.util.GoogleAdmob

@Composable
internal actual fun PlatformGateOverlayHost(
    appComponent: AppComponent,
    showForceUpdateDialog: Boolean,
    pendingAdGate: PendingAdGateAction?,
    showNetworkRetryError: Boolean,
    networkRetryAttempts: Int,
    onRetryNetwork: () -> Boolean,
    onContinueOffline: () -> Unit,
    onClearAdGate: () -> Unit,
    onRetryFailed: () -> Unit,
) {
    val forceUpdateState by appComponent.forceUpdateCoordinator.uiState.collectAsState()
    val latestPendingAdGate by rememberUpdatedState(pendingAdGate)
    val activeGate = pendingAdGate
    if (activeGate != null && !forceUpdateState.isUpdateRequired) {
        NetworkRequiredDialog(
            showRetryError = showNetworkRetryError,
            retryAttemptCount = networkRetryAttempts,
            onRetry = {
                if (latestPendingAdGate !== activeGate) return@NetworkRequiredDialog
                if (onRetryNetwork()) {
                    onClearAdGate()
                    activeGate.onProceed()
                } else {
                    onRetryFailed()
                }
            },
            onContinueOffline = {
                if (latestPendingAdGate !== activeGate) return@NetworkRequiredDialog
                onClearAdGate()
                onContinueOffline()
                activeGate.onProceed()
            },
            onDismiss = {
                if (latestPendingAdGate !== activeGate) return@NetworkRequiredDialog
                onClearAdGate()
                activeGate.onDismiss()
            },
        )
    }

    if (showForceUpdateDialog && forceUpdateState.isUpdateRequired) {
        ForceUpdateDialog(
            onUpdateClick = {
                appComponent.forceUpdateCoordinator.onUpdateClick()
            },
        )
    }
}

@Composable
internal actual fun PlatformDebugAdToggle(
    visible: Boolean,
    onToggle: (() -> Unit)?,
) {
    if (!visible) return
    val isDebugAdEnabled = GoogleAdmob.isDebugAdEnabled
    val toggleAction = onToggle ?: {
        GoogleAdmob.isDebugAdEnabled = !GoogleAdmob.isDebugAdEnabled
    }
    RoundedCornerText(
        text = if (isDebugAdEnabled) "Ad ON" else "Ad OFF",
        color = if (isDebugAdEnabled) Color(0xFFFF5252) else Color(0xFF9E9E9E),
        fontSize = 12.sp,
        onClick = toggleAction,
    )
}
