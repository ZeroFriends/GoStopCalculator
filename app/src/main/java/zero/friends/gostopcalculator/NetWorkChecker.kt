package zero.friends.gostopcalculator

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.tatarka.inject.annotations.Inject
import zero.friends.gostopcalculator.util.log
import java.util.concurrent.atomic.AtomicBoolean

internal fun NetworkCapabilities?.isValidatedInternet(): Boolean {
    return this != null &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

internal fun <T> resolveConnectedAfterLoss(
    activeNetwork: T?,
    lostNetwork: T,
    fallbackCheck: () -> Boolean,
): Boolean {
    if (activeNetwork != null && activeNetwork == lostNetwork) return false
    return fallbackCheck()
}

internal fun <T> resolveConnectedFromCapabilities(
    activeNetwork: T?,
    changedNetwork: T,
    isValidatedInternet: Boolean,
    fallbackCheck: () -> Boolean,
): Boolean {
    if (activeNetwork == null || activeNetwork == changedNetwork) {
        return isValidatedInternet
    }
    return fallbackCheck()
}

@Inject
class NetWorkChecker(
    private val context: Context,
) {
    private val callbackRegistered = AtomicBoolean(false)
    private val _isConnected = MutableStateFlow(isCurrentlyConnected())
    private val isConnectedFlow: StateFlow<Boolean> = _isConnected.asStateFlow()
    val isConnected: StateFlow<Boolean>
        get() {
            ensureCallbackRegistered()
            return isConnectedFlow
        }

    fun isCurrentlyConnected(): Boolean {
        return runCatching {
            val connectivityManager = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val network = connectivityManager.activeNetwork ?: return false
            connectivityManager.getNetworkCapabilities(network).isValidatedInternet()
        }.getOrElse { error ->
            log.e("Failed to check network connectivity: ${error.message}")
            false
        }
    }

    private fun ensureCallbackRegistered() {
        if (!callbackRegistered.compareAndSet(false, true)) return

        val connectivityManager = runCatching {
            context.getSystemService(ConnectivityManager::class.java)
        }.getOrNull() ?: run {
            callbackRegistered.set(false)
            return
        }

        runCatching {
            _isConnected.value = isCurrentlyConnected()
            connectivityManager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onLost(network: Network) {
                    super.onLost(network)
                    _isConnected.value = resolveConnectedAfterLoss(
                        activeNetwork = connectivityManager.activeNetwork,
                        lostNetwork = network,
                        fallbackCheck = ::isCurrentlyConnected,
                    )
                }

                override fun onAvailable(network: Network) {
                    super.onAvailable(network)
                    _isConnected.value = isCurrentlyConnected()
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    super.onCapabilitiesChanged(network, networkCapabilities)
                    _isConnected.value = resolveConnectedFromCapabilities(
                        activeNetwork = connectivityManager.activeNetwork,
                        changedNetwork = network,
                        isValidatedInternet = networkCapabilities.isValidatedInternet(),
                        fallbackCheck = ::isCurrentlyConnected,
                    )
                }
            })
        }.onFailure { error ->
            callbackRegistered.set(false)
            log.e("Failed to register network callback: ${error.message}")
        }
    }
}
