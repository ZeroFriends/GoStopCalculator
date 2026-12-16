package zero.friends.gostopcalculator.util.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import zero.friends.gostopcalculator.navigation.LocalScreenVisible

@Composable
fun TrackScreenView(
    screenName: String,
    screenClass: String = screenName,
    enabled: Boolean = true,
) {
    val isScreenVisible = LocalScreenVisible.current
    LaunchedEffect(isScreenVisible, enabled, screenName, screenClass) {
        if (isScreenVisible && enabled) {
            AnalyticsTrackerRegistry.trackScreenViewIfChanged(
                screenName = screenName,
                screenClass = screenClass,
            )
        }
    }
}
