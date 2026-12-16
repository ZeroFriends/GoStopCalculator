package zero.friends.gostopcalculator.ads

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import platform.UIKit.UIView
import zero.friends.gostopcalculator.isIosDebugBuild
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement
import zero.friends.gostopcalculator.ui.ads.GoStopNativeAdSlotState
import zero.friends.gostopcalculator.ui.ads.NativeAdSlotProvider
import zero.friends.gostopcalculator.util.GoogleAdmob
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

interface IosInterstitialAdLauncher {
    fun showAd(onCompleted: () -> Unit)
}

private object NoOpIosInterstitialAdLauncher : IosInterstitialAdLauncher {
    override fun showAd(onCompleted: () -> Unit) {
        onCompleted()
    }
}

@OptIn(ExperimentalAtomicApi::class)
object IosInterstitialAdLauncherRegistry {
    private val launcherRef = AtomicReference<IosInterstitialAdLauncher?>(null)

    fun install(launcher: IosInterstitialAdLauncher) {
        launcherRef.store(launcher)
    }

    fun current(): IosInterstitialAdLauncher = launcherRef.load() ?: NoOpIosInterstitialAdLauncher
}

interface IosNativeAdHandle {
    fun createView(): UIView
    fun dispose()
}

interface IosNativeAdLoader {
    fun loadNativeAd(
        placementSlotKey: String,
        onLoaded: (IosNativeAdHandle) -> Unit,
        onFailed: () -> Unit,
    ): () -> Unit
}

internal class IosNativeAdSlotProvider(
    private val loader: IosNativeAdLoader,
) : NativeAdSlotProvider {
    private class IosNativeAdSlotState(
        val placement: GoStopAdPlacement,
    ) : GoStopNativeAdSlotState {
        var handle by mutableStateOf<IosNativeAdHandle?>(null)
        var isLoading: Boolean = false
        var activeGeneration: Long = 0L
        var isDisposed: Boolean = false
        var cancelLoad: (() -> Unit)? = null

        override val isLoaded: Boolean
            get() = handle != null

        fun clearAndRelease() {
            activeGeneration++
            isLoading = false
            cancelLoad?.invoke()
            cancelLoad = null
            handle?.dispose()
            handle = null
        }

        fun dispose() {
            isDisposed = true
            clearAndRelease()
        }
    }

    @Composable
    override fun rememberSlotState(
        placement: GoStopAdPlacement,
        enabled: Boolean,
    ): GoStopNativeAdSlotState {
        val state = remember(placement) { IosNativeAdSlotState(placement) }
        val isDebugAdEnabled = GoogleAdmob.isDebugAdEnabled
        val effectiveEnabled = enabled && (!isIosDebugBuild || isDebugAdEnabled)
        val currentEffectiveEnabled by rememberUpdatedState(effectiveEnabled)

        DisposableEffect(state) {
            onDispose {
                state.dispose()
            }
        }

        LaunchedEffect(state, effectiveEnabled) {
            if (!effectiveEnabled) {
                state.clearAndRelease()
                return@LaunchedEffect
            }
            if (state.handle != null || state.isLoading || state.isDisposed) {
                return@LaunchedEffect
            }
            state.isLoading = true
            val requestGeneration = ++state.activeGeneration
            state.cancelLoad = loader.loadNativeAd(
                placementSlotKey = placement.slotKey,
                onLoaded = { nativeAdHandle ->
                    if (state.isDisposed || !currentEffectiveEnabled || requestGeneration != state.activeGeneration) {
                        nativeAdHandle.dispose()
                        return@loadNativeAd
                    }
                    state.isLoading = false
                    state.cancelLoad = null
                    state.handle?.dispose()
                    state.handle = nativeAdHandle
                },
                onFailed = {
                    if (requestGeneration == state.activeGeneration) {
                        state.isLoading = false
                        state.cancelLoad = null
                    }
                },
            )
        }

        return state
    }

    @Composable
    override fun RenderNativeAdContent(
        state: GoStopNativeAdSlotState,
        modifier: Modifier,
    ) {
        val handle = (state as? IosNativeAdSlotState)?.handle ?: return
        key(handle) {
            UIKitView(
                factory = { handle.createView() },
                modifier = modifier
                    .fillMaxWidth()
                    .height(72.dp),
            )
        }
    }
}
