package zero.friends.gostopcalculator.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val ColorPalette = lightColors(
    surface = Color.White,
    primary = GoStopColor,
)

@Composable
fun GoStopTheme(
    backgroundColor: Color = ColorPalette.background,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colors = ColorPalette,
        typography = Typography,
        shapes = Shapes,
    ) {
        if (backgroundColor == Color.Transparent || backgroundColor == Color.Unspecified) {
            content()
        } else {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = backgroundColor,
            ) {
                content()
            }
        }
    }
}
