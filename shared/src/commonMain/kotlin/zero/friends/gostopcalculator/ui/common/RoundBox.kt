package zero.friends.gostopcalculator.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.LoserOption
import zero.friends.domain.model.ScoreOption
import zero.friends.domain.usecase.calculate.isGoBakSoloCoverageMode
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.detail
import zero.friends.gostopcalculator.shared.generated.resources.ic_more_black
import zero.friends.gostopcalculator.shared.generated.resources.round_more_cd_format
import zero.friends.gostopcalculator.shared.generated.resources.round_number_format
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge

@Composable
fun RoundBox(
    modifier: Modifier = Modifier,
    index: Int? = null,
    roundName: String = "",
    gamers: List<Gamer> = emptyList(),
    onClickDetail: (() -> Unit)? = null,
    onClickMore: (() -> Unit)? = null,
) {
    val winnerIndex = remember(gamers) {
        val declaredIdx = gamers.indexOfFirst { it.winnerOption != null }
        if (declaredIdx >= 0) declaredIdx else gamers.indexOfFirst { ScoreOption.ThreeFuck in it.scoreOption }
    }
    val hasDeclaredScoringWinner = remember(gamers, winnerIndex) {
        gamers.getOrNull(winnerIndex)?.let { g ->
            g.winnerOption != null && (g.score > 0 || g.go > 0)
        } == true
    }
    val loserCount = remember(gamers, winnerIndex) {
        gamers.indices.count { idx -> idx != winnerIndex && gamers[idx].sellerOption == null }
    }
    val hasGoBakPayer = remember(gamers, winnerIndex) {
        gamers.indices.any { idx ->
            val g = gamers[idx]
            idx != winnerIndex && g.sellerOption == null && LoserOption.GoBak in g.loserOption
        }
    }
    val isSoloGoBakCoverage = remember(loserCount) {
        isGoBakSoloCoverageMode(loserCount)
    }

    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (index != null) {
                val defaultTitle = stringResource(Res.string.round_number_format, index + 1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (roundName.isBlank()) {
                        Text(
                            text = defaultTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoreTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatusPillBadge(
                                text = defaultTitle,
                                backgroundColor = ScoreSoftPinkBg,
                                textColor = ScorePrimaryRed,
                                borderColor = ScoreSoftPinkBorder,
                                fontSize = 11.sp,
                                horizontalPadding = 8.dp,
                                verticalPadding = 3.dp,
                            )
                            Text(
                                text = roundName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoreTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }

                    if (onClickMore != null) {
                        val moreTargetLabel = if (roundName.isNotBlank()) {
                            "$defaultTitle $roundName"
                        } else {
                            defaultTitle
                        }
                        Surface(
                            modifier = Modifier
                                .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                .clip(CircleShape)
                                .testTag("round_more_button_${index}")
                                .clickable(role = Role.Button, onClick = onClickMore),
                            shape = CircleShape,
                            color = Color.Transparent,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(Res.drawable.ic_more_black),
                                    contentDescription = stringResource(
                                        Res.string.round_more_cd_format,
                                        moreTargetLabel,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = if (index == null) 12.dp else 4.dp,
                        bottom = 12.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                gamers.forEachIndexed { idx, gamer ->
                    val isWinner = idx == winnerIndex
                    val isSeller = !isWinner && gamer.sellerOption != null
                    val isGoBakExempt = hasDeclaredScoringWinner &&
                        !isWinner &&
                        !isSeller &&
                        isSoloGoBakCoverage &&
                        hasGoBakPayer &&
                        LoserOption.GoBak !in gamer.loserOption

                    GamerItem(
                        index = idx,
                        gamer = gamer,
                        isWinner = isWinner,
                        isSeller = isSeller,
                        isGoBakExempt = isGoBakExempt,
                    )
                }
            }

            if (onClickDetail != null) {
                Divider(color = ScoreCardBorder, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .clickable(role = Role.Button, onClick = onClickDetail)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.detail),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ScoreMutedText,
                    )
                }
            }
        }
    }
}
