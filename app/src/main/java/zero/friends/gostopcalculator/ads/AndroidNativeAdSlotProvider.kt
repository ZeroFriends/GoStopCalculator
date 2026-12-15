package zero.friends.gostopcalculator.ads

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.common.AdChoicesPlacement
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.VideoOptions
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import zero.friends.gostopcalculator.BuildConfig
import zero.friends.gostopcalculator.NetWorkChecker
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement
import zero.friends.gostopcalculator.ui.ads.GoStopNativeAdSlotState
import zero.friends.gostopcalculator.ui.ads.NativeAdSlotProvider
import zero.friends.gostopcalculator.util.log
import zero.friends.gostopcalculator.util.GoogleAdmob as SharedGoogleAdmob

/**
 * Process-scoped Android provider backed by GMA Next-Gen `NativeAdLoader`, sharing a single
 * network connectivity subscription across all screens to avoid NetworkCallback leaks.
 */
class AndroidNativeAdSlotProvider(
    netWorkChecker: NetWorkChecker,
) : NativeAdSlotProvider {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _isConnected = MutableStateFlow(netWorkChecker.isCurrentlyConnected())
    private val isConnectedFlow = _isConnected.asStateFlow()

    init {
        netWorkChecker { connected ->
            _isConnected.value = connected
        }
    }

    private class AndroidNativeAdSlotState(
        val placement: GoStopAdPlacement,
    ) : GoStopNativeAdSlotState {
        var nativeAd by mutableStateOf<NativeAd?>(null)
        var isLoading: Boolean = false
        var activeGeneration: Long = 0L
        var isDisposed: Boolean = false

        override val isLoaded: Boolean
            get() = nativeAd != null

        fun clearAndDestroyAd() {
            activeGeneration++
            isLoading = false
            nativeAd?.destroy()
            nativeAd = null
        }

        fun dispose() {
            isDisposed = true
            clearAndDestroyAd()
        }
    }

    @Composable
    override fun rememberSlotState(
        placement: GoStopAdPlacement,
        enabled: Boolean,
    ): GoStopNativeAdSlotState {
        val state = remember(placement) { AndroidNativeAdSlotState(placement) }
        val context = LocalContext.current
        val currentEnabled by rememberUpdatedState(enabled)
        val isSdkInitialized by MobileAdsSdkInitializer.isInitialized.collectAsState()
        val isConnected by isConnectedFlow.collectAsState()
        val isDebugAdEnabled = SharedGoogleAdmob.isDebugAdEnabled
        val effectiveAdUnitId = if (!enabled) {
            null
        } else {
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = BuildConfig.DEBUG,
                isDebugAdEnabled = isDebugAdEnabled,
                configuredAdUnitId = configuredNativeAdUnitId(placement),
            )
        }

        DisposableEffect(state) {
            onDispose {
                state.dispose()
            }
        }

        LaunchedEffect(state, effectiveAdUnitId, isSdkInitialized, isConnected) {
            if (effectiveAdUnitId == null) {
                state.clearAndDestroyAd()
                return@LaunchedEffect
            }
            if (!isSdkInitialized) {
                MobileAdsSdkInitializer.ensureInitialized(context)
                return@LaunchedEffect
            }
            if (state.nativeAd != null || state.isLoading || !isConnected) {
                return@LaunchedEffect
            }

            state.isLoading = true
            val requestGeneration = ++state.activeGeneration
            val videoOptions = VideoOptions.Builder()
                .setStartMuted(true)
                .build()
            val adRequest = NativeAdRequest.Builder(
                effectiveAdUnitId,
                listOf(NativeAd.NativeAdType.NATIVE),
            )
                .setAdChoicesPlacement(AdChoicesPlacement.TOP_RIGHT)
                .setVideoOptions(videoOptions)
                .build()

            try {
                NativeAdLoader.load(
                    adRequest,
                    object : NativeAdLoaderCallback {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            mainHandler.post {
                                val stillEnabled = currentEnabled &&
                                    !state.isDisposed &&
                                    requestGeneration == state.activeGeneration &&
                                    (!BuildConfig.DEBUG || SharedGoogleAdmob.isDebugAdEnabled)
                                val hasValidHeadline = !nativeAd.headline.isNullOrBlank()
                                if (!stillEnabled || !hasValidHeadline) {
                                    nativeAd.destroy()
                                    if (requestGeneration == state.activeGeneration) {
                                        state.isLoading = false
                                    }
                                    return@post
                                }
                                state.isLoading = false
                                state.nativeAd?.destroy()
                                state.nativeAd = nativeAd
                                log.d("NativeAd loaded for placement=${placement.slotKey}")
                            }
                        }

                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            mainHandler.post {
                                if (requestGeneration == state.activeGeneration) {
                                    state.isLoading = false
                                }
                                log.d(
                                    "NativeAd failed for placement=${placement.slotKey}: " +
                                        "code=${adError.code}, message=${adError.message}"
                                )
                            }
                        }
                    },
                )
            } catch (ce: CancellationException) {
                if (requestGeneration == state.activeGeneration) {
                    state.isLoading = false
                }
                throw ce
            } catch (error: Throwable) {
                if (requestGeneration == state.activeGeneration) {
                    state.isLoading = false
                }
                log.e("NativeAdLoader.load threw for placement=${placement.slotKey}: ${error.message}")
            }
        }

        return state
    }

    @Composable
    override fun RenderNativeAdContent(
        state: GoStopNativeAdSlotState,
        modifier: Modifier,
    ) {
        val nativeAd = (state as? AndroidNativeAdSlotState)?.nativeAd ?: return
        AndroidView(
            factory = GoStopNativeAdViewFactory::create,
            modifier = modifier,
            update = { view ->
                GoStopNativeAdViewFactory.bind(view, nativeAd)
            },
            onRelease = GoStopNativeAdViewFactory::release,
        )
    }
}
