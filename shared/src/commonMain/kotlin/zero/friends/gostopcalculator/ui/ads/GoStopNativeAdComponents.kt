package zero.friends.gostopcalculator.ui.ads

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import zero.friends.gostopcalculator.ui.board.score.common.ScoreBorderNeutral
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCanvasBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder

@Composable
fun rememberGoStopNativeAdSlotState(
    placement: GoStopAdPlacement,
    enabled: Boolean = true,
): GoStopNativeAdSlotState {
    val provider = NativeAdSlotProviderRegistry.current() ?: return EmptyGoStopNativeAdSlotState
    return provider.rememberSlotState(placement = placement, enabled = enabled)
}

fun LazyListScope.goStopNativeAdFooterItem(
    key: String,
    state: GoStopNativeAdSlotState,
    visible: Boolean,
) {
    if (!visible) return
    item(key = key, contentType = "native_ad") {
        Spacer(modifier = Modifier.height(6.dp))
        GoStopNativeAdCard(state = state)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun GoStopNativeAdCard(
    state: GoStopNativeAdSlotState,
    modifier: Modifier = Modifier,
) {
    if (!state.isLoaded) return
    val provider = NativeAdSlotProviderRegistry.current() ?: return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gostop_native_ad_card"),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
    ) {
        provider.RenderNativeAdContent(
            state = state,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun GoStopNativeAdBottomDock(
    state: GoStopNativeAdSlotState,
    modifier: Modifier = Modifier,
    backgroundColor: Color = ScoreCanvasBg,
) {
    if (!state.isLoaded) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .testTag("gostop_native_ad_dock"),
    ) {
        Divider(color = ScoreBorderNeutral, thickness = 1.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            GoStopNativeAdCard(state = state)
        }
    }
}
