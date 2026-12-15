package zero.friends.gostopcalculator.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zero.friends.gostopcalculator.theme.DarkGray
import zero.friends.gostopcalculator.theme.OrangeyRed

@Composable
fun TitleText(modifier: Modifier = Modifier, text: String) {
    Text(
        modifier = modifier,
        text = text,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    )
}

@Composable
fun SubTitleText(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = DarkGray
    )
}

@Composable
fun RoundedCornerText(
    text: String,
    color: Color = OrangeyRed,
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val shape = remember { RoundedCornerShape((12.5).dp) }
    Surface(
        modifier = modifier
            .border(
                BorderStroke(
                    width = 1.dp,
                    color = color
                ),
                shape = shape
            )
            .clip(shape)
            .clickable(
                onClick = onClick ?: {},
                enabled = onClick != null,
                role = Role.Button
            ),
    ) {
        Box(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
