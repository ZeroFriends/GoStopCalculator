package zero.friends.gostopcalculator.ui.common

import androidx.compose.runtime.Composable
import zero.friends.gostopcalculator.di.AppComponent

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
) = Unit

@Composable
internal actual fun PlatformDebugAdToggle(
    visible: Boolean,
    onToggle: (() -> Unit)?,
) = Unit
