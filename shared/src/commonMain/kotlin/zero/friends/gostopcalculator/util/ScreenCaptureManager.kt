package zero.friends.gostopcalculator.util

import androidx.compose.ui.graphics.layer.GraphicsLayer

enum class ShareLaunchResult {
    LAUNCHED_ASYNC,
    PRESENTED_WITH_CALLBACK,
    FAILED,
}

expect class ScreenCaptureManager() {
    suspend fun captureAndShare(
        graphicsLayer: GraphicsLayer,
        authority: String = "zero.friends.gostopcalculator.fileprovider",
        fileNamePrefix: String = "result_share",
        onShareCompleted: () -> Unit = {},
    ): ShareLaunchResult
}
