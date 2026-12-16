package zero.friends.gostopcalculator.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.ic_more_black
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBorder

private val NagariStripBg = Color(0xFFFFF1F1)
private val NagariStripText = Color(0xFFF04452)

@Composable
fun NagariFloatingStrip(
    text: String,
    modifier: Modifier = Modifier,
    moreContentDescription: String? = null,
    onClickMore: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NagariStripBg)
            .testTag("nagari_floating_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (onClickMore != null) 48.dp else 32.dp)
                .padding(
                    start = 16.dp,
                    end = if (onClickMore != null) 4.dp else 16.dp,
                    top = if (onClickMore != null) 0.dp else 6.dp,
                    bottom = if (onClickMore != null) 0.dp else 6.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (onClickMore != null) {
                Arrangement.SpaceBetween
            } else {
                Arrangement.Center
            },
        ) {
            Row(
                modifier = if (onClickMore != null) {
                    Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp)
                } else {
                    Modifier
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (onClickMore != null) {
                    Arrangement.Start
                } else {
                    Arrangement.Center
                },
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(ScorePrimaryRed)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NagariStripText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (onClickMore != null) {
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .testTag("nagari_strip_more_button")
                        .clickable(
                            role = Role.Button,
                            onClick = onClickMore,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_more_black),
                        contentDescription = moreContentDescription,
                        colorFilter = ColorFilter.tint(NagariStripText),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Divider(color = ScoreSoftPinkBorder, thickness = 1.dp)
    }
}
