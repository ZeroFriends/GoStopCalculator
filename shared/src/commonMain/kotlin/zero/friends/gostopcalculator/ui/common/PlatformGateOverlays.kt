package zero.friends.gostopcalculator.ui.common

import androidx.compose.runtime.Composable
import zero.friends.gostopcalculator.di.AppComponent

internal data class PendingAdGateAction(
    val onProceed: () -> Unit,
    val onDismiss: () -> Unit = {},
)

@Composable
internal expect fun PlatformGateOverlayHost(
    appComponent: AppComponent,
    showForceUpdateDialog: Boolean,
    pendingAdGate: PendingAdGateAction?,
    showNetworkRetryError: Boolean,
    networkRetryAttempts: Int,
    onRetryNetwork: () -> Boolean,
    onContinueOffline: () -> Unit,
    onClearAdGate: () -> Unit,
    onRetryFailed: () -> Unit,
)

@Composable
internal expect fun PlatformDebugAdToggle(
    visible: Boolean,
    onToggle: (() -> Unit)?,
)
