package zero.friends.gostopcalculator.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.resources.stringResource
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.force_update_badge
import zero.friends.gostopcalculator.shared.generated.resources.force_update_button
import zero.friends.gostopcalculator.shared.generated.resources.force_update_description
import zero.friends.gostopcalculator.shared.generated.resources.force_update_title
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge

@Composable
fun ForceUpdateDialog(
    onUpdateClick: () -> Unit,
) {
    BackHandler(enabled = true) { }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        ForceUpdateCard(
            onUpdateClick = onUpdateClick,
        )
    }
}

@Composable
fun ForceUpdateFullScreenOverlay(
    onUpdateClick: () -> Unit,
) {
    BackHandler(enabled = true) { }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true },
        contentAlignment = Alignment.Center,
    ) {
        // 스크림을 별도 형제로 두어 스크린 리더가 배경을 클릭 가능한 버튼으로 읽지 않고 터치 통과만 막는다.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            event.changes.forEach { it.consume() }
                        }
                    }
                },
        )
        ForceUpdateCard(
            onUpdateClick = onUpdateClick,
        )
    }
}

@Composable
private fun ForceUpdateCard(
    onUpdateClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .enableTestTagsAsResourceId()
            .testTag("force_update_dialog"),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        elevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ScoreSoftPinkBg),
                contentAlignment = Alignment.Center,
            ) {
                UpdateArrowIcon(
                    color = ScorePrimaryRed,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            StatusPillBadge(
                text = stringResource(Res.string.force_update_badge),
                backgroundColor = ScoreSoftPinkBg,
                textColor = ScorePrimaryRed,
                leadingDotColor = ScorePrimaryRed,
                horizontalPadding = 10.dp,
                verticalPadding = 4.dp,
                fontSize = 11.5.sp,
                maxLines = 2,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(Res.string.force_update_title),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = ScoreTextDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(Res.string.force_update_description),
                fontSize = 13.5.sp,
                color = ScoreMutedText,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onUpdateClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = ScorePrimaryRed,
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("force_update_button"),
            ) {
                Text(
                    text = stringResource(Res.string.force_update_button),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun UpdateArrowIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.085f
        val strokeStyle = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // Upward arrow shaft + head
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.68f),
            end = Offset(w * 0.5f, h * 0.24f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        val arrowHead = Path().apply {
            moveTo(w * 0.31f, h * 0.43f)
            lineTo(w * 0.5f, h * 0.24f)
            lineTo(w * 0.69f, h * 0.43f)
        }
        drawPath(path = arrowHead, color = color, style = strokeStyle)

        // Base tray
        val tray = Path().apply {
            moveTo(w * 0.22f, h * 0.66f)
            lineTo(w * 0.22f, h * 0.77f)
            lineTo(w * 0.78f, h * 0.77f)
            lineTo(w * 0.78f, h * 0.66f)
        }
        drawPath(path = tray, color = color, style = strokeStyle)
    }
}
