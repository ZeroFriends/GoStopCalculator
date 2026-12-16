package zero.friends.gostopcalculator.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

/**
 * UI-level state for a native ad slot without exposing platform SDK types to shared KMP code.
 */
@Stable
interface GoStopNativeAdSlotState {
    val isLoaded: Boolean
}

object EmptyGoStopNativeAdSlotState : GoStopNativeAdSlotState {
    override val isLoaded: Boolean = false
}

/**
 * Platform bridge that manages native ad lifecycle per placement and renders its contents.
 */
interface NativeAdSlotProvider {
    @Composable
    fun rememberSlotState(
        placement: GoStopAdPlacement,
        enabled: Boolean = true,
    ): GoStopNativeAdSlotState

    @Composable
    fun RenderNativeAdContent(
        state: GoStopNativeAdSlotState,
        modifier: Modifier,
    )
}

@OptIn(ExperimentalAtomicApi::class)
object NativeAdSlotProviderRegistry {
    private val providerRef = AtomicReference<NativeAdSlotProvider?>(null)

    fun install(provider: NativeAdSlotProvider) {
        providerRef.store(provider)
    }

    fun current(): NativeAdSlotProvider? = providerRef.load()

    fun reset() {
        providerRef.store(null)
    }
}
