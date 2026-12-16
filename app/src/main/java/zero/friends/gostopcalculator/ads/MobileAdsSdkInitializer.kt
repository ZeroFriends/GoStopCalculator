package zero.friends.gostopcalculator.ads

import android.content.Context
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import zero.friends.gostopcalculator.BuildConfig
import zero.friends.gostopcalculator.util.log
import kotlin.coroutines.cancellation.CancellationException

/**
 * Coordinates one-time process-wide initialization for GMA Next-Gen SDK on a background dispatcher
 * and marshals readiness callbacks back onto the main thread.
 */
object MobileAdsSdkInitializer {
    private enum class InitAction {
        READY,
        ALREADY_INITIALIZING,
        START_INITIALIZATION,
    }

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val lock = Any()
    private var isInitializing = false
    private val pendingCallbacks = mutableListOf<() -> Unit>()
    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        log.e("MobileAdsSdkInitializer coroutine failed: ${throwable.message}")
    }
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)
    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + exceptionHandler)

    fun ensureInitialized(
        context: Context,
        onReadyMain: (() -> Unit)? = null,
    ) {
        val action = synchronized(lock) {
            if (_isInitialized.value || runCatching { MobileAds.isInitialized }.getOrDefault(false)) {
                _isInitialized.value = true
                isInitializing = false
                InitAction.READY
            } else {
                if (onReadyMain != null) {
                    pendingCallbacks += onReadyMain
                }
                if (isInitializing) {
                    InitAction.ALREADY_INITIALIZING
                } else {
                    isInitializing = true
                    InitAction.START_INITIALIZATION
                }
            }
        }

        if (action == InitAction.READY) {
            if (onReadyMain != null) {
                mainScope.launch {
                    runCatching { onReadyMain() }
                        .onFailure { error -> log.e("MobileAds readiness callback failed: ${error.message}") }
                }
            }
            return
        }
        if (action == InitAction.ALREADY_INITIALIZING) return

        val appContext = context.applicationContext ?: context
        backgroundScope.launch {
            try {
                val config = InitializationConfig.Builder(BuildConfig.ADMOB_APP_ID).build()
                MobileAds.initialize(appContext, config) { status ->
                    log.d("MobileAds.initialize completed. status=$status")
                    val callbacksToRun = synchronized(lock) {
                        _isInitialized.value = true
                        isInitializing = false
                        pendingCallbacks.toList().also { pendingCallbacks.clear() }
                    }
                    mainScope.launch {
                        callbacksToRun.forEach { callback ->
                            runCatching { callback() }
                                .onFailure { error -> log.e("MobileAds readiness callback failed: ${error.message}") }
                        }
                    }
                }
            } catch (ce: CancellationException) {
                synchronized(lock) {
                    pendingCallbacks.clear()
                    isInitializing = false
                }
                throw ce
            } catch (error: Throwable) {
                synchronized(lock) {
                    pendingCallbacks.clear()
                    isInitializing = false
                }
                log.e("MobileAds.initialize failed: ${error.message}")
            }
        }
    }
}
