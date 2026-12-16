package zero.friends.gostopcalculator.ui.board.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Target
import zero.friends.domain.usecase.calculate.calculateNagariMultiplier
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.ic_hero_calculate
import zero.friends.gostopcalculator.shared.generated.resources.ic_hero_trophy
import zero.friends.gostopcalculator.shared.generated.resources.nagari_label
import zero.friends.gostopcalculator.shared.generated.resources.nagari_result_banner_cleared
import zero.friends.gostopcalculator.shared.generated.resources.nagari_result_banner_single_format
import zero.friends.gostopcalculator.shared.generated.resources.nagari_result_banner_streak_format
import zero.friends.gostopcalculator.shared.generated.resources.result_badge_even
import zero.friends.gostopcalculator.shared.generated.resources.result_badge_net_gain
import zero.friends.gostopcalculator.shared.generated.resources.result_badge_net_loss
import zero.friends.gostopcalculator.shared.generated.resources.result_base_pot_badge
import zero.friends.gostopcalculator.shared.generated.resources.result_detail_title
import zero.friends.gostopcalculator.shared.generated.resources.result_no_transfer
import zero.friends.gostopcalculator.shared.generated.resources.result_player_count_badge_format
import zero.friends.gostopcalculator.shared.generated.resources.result_player_count_short_format
import zero.friends.gostopcalculator.shared.generated.resources.result_transfer_receive_badge
import zero.friends.gostopcalculator.shared.generated.resources.result_transfer_send_badge
import zero.friends.gostopcalculator.shared.generated.resources.round_number_format
import zero.friends.gostopcalculator.shared.generated.resources.rule_three_fuck
import zero.friends.gostopcalculator.shared.generated.resources.won
import zero.friends.gostopcalculator.theme.Blue
import zero.friends.gostopcalculator.ui.board.score.common.PlayerIndexBadge
import zero.friends.gostopcalculator.ui.board.score.common.ResultSoftBlueBg
import zero.friends.gostopcalculator.ui.board.score.common.ResultSoftBlueBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreBorderNeutral
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDisabledBadgeBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSubtleGray
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSummaryCardBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge
import zero.friends.gostopcalculator.util.getMoneyColor
import zero.friends.gostopcalculator.util.separateComma
import kotlin.math.abs

@Composable
internal fun ResultHeroCard(
    icon: DrawableResource,
    title: String,
    subtitle: String,
    playerCount: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(ScoreSoftPinkBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = ScorePrimaryRed,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = ScoreTextDark,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = ScoreMutedText,
                textAlign = TextAlign.Center
            )
            if (playerCount > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                StatusPillBadge(
                    text = stringResource(Res.string.result_player_count_badge_format, playerCount),
                    backgroundColor = ScoreSummaryCardBg,
                    textColor = ScoreTextDark,
                    borderColor = ScoreCardBorder,
                    fontSize = 11.5.sp,
                    horizontalPadding = 12.dp,
                    verticalPadding = 6.dp
                )
            }
        }
    }
}

@Composable
internal fun DetailHeroCard(
    roundNumber: Int = 0,
    roundName: String = "",
    isNagari: Boolean = false,
    nagariStreak: Int = 0,
    playerCount: Int,
    potSummary: RoundTraceFormatter.RoundBasePotSummary?,
) {
    val subtitle = when {
        isNagari && roundNumber > 0 -> {
            val baseRound = stringResource(Res.string.round_number_format, roundNumber)
            val nagariWord = stringResource(Res.string.nagari_label)
            if (roundName.isNotBlank()) "$baseRound · $roundName · $nagariWord" else "$baseRound · $nagariWord"
        }
        isNagari -> {
            val nagariWord = stringResource(Res.string.nagari_label)
            if (roundName.isNotBlank()) "$roundName · $nagariWord" else nagariWord
        }
        else -> roundName
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ScoreSoftPinkBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                if (isNagari) Res.drawable.ic_hero_calculate else Res.drawable.ic_hero_trophy
                            ),
                            contentDescription = null,
                            tint = ScorePrimaryRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = stringResource(Res.string.result_detail_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoreTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ScoreMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (playerCount > 0) {
                    StatusPillBadge(
                        text = stringResource(Res.string.result_player_count_short_format, playerCount),
                        backgroundColor = ScoreSummaryCardBg,
                        textColor = ScoreMutedText,
                        borderColor = ScoreCardBorder,
                        fontSize = 11.5.sp,
                        horizontalPadding = 10.dp,
                        verticalPadding = 5.dp
                    )
                }
            }

            if (isNagari) {
                val nagariBannerText = when {
                    nagariStreak <= 0 -> stringResource(Res.string.nagari_result_banner_cleared)
                    nagariStreak == 1 -> stringResource(
                        Res.string.nagari_result_banner_single_format,
                        calculateNagariMultiplier(1),
                    )
                    else -> stringResource(
                        Res.string.nagari_result_banner_streak_format,
                        calculateNagariMultiplier(nagariStreak),
                        nagariStreak,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ScoreSoftPinkBg,
                    border = BorderStroke(1.dp, ScoreSoftPinkBorder),
                ) {
                    if (nagariBannerText.length > 26) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPillBadge(
                                    text = stringResource(Res.string.nagari_label),
                                    backgroundColor = ScorePrimaryRed,
                                    textColor = Color.White,
                                    fontSize = 10.5.sp,
                                    horizontalPadding = 8.dp,
                                    verticalPadding = 3.dp,
                                )
                                Text(
                                    text = "0${stringResource(Res.string.won)}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTextDark,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            Text(
                                text = nagariBannerText,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = ScoreTextDark,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StatusPillBadge(
                                    text = stringResource(Res.string.nagari_label),
                                    backgroundColor = ScorePrimaryRed,
                                    textColor = Color.White,
                                    fontSize = 10.5.sp,
                                    horizontalPadding = 8.dp,
                                    verticalPadding = 3.dp,
                                )
                                Text(
                                    text = nagariBannerText,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ScoreTextDark,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                            Text(
                                text = "0${stringResource(Res.string.won)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoreTextDark,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            } else if (potSummary != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ScoreSoftPinkBg,
                    border = BorderStroke(1.dp, ScoreSoftPinkBorder)
                ) {
                    val useStackedLayout = !potSummary.isThreeFuck &&
                        potSummary.potAmountText.isNotEmpty() &&
                        potSummary.formulaText.length > 26
                    if (useStackedLayout) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPillBadge(
                                    text = stringResource(Res.string.result_base_pot_badge),
                                    backgroundColor = ScorePrimaryRed,
                                    textColor = Color.White,
                                    fontSize = 10.5.sp,
                                    horizontalPadding = 8.dp,
                                    verticalPadding = 3.dp
                                )
                                Text(
                                    text = potSummary.potAmountText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTextDark,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Text(
                                text = potSummary.formulaText,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = ScoreTextDark,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = if (potSummary.potAmountText.isNotEmpty()) 8.dp else 0.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPillBadge(
                                    text = if (potSummary.isThreeFuck) {
                                        stringResource(Res.string.rule_three_fuck)
                                    } else {
                                        stringResource(Res.string.result_base_pot_badge)
                                    },
                                    backgroundColor = ScorePrimaryRed,
                                    textColor = Color.White,
                                    fontSize = 10.5.sp,
                                    horizontalPadding = 8.dp,
                                    verticalPadding = 3.dp
                                )
                                Text(
                                    text = potSummary.formulaText,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ScoreTextDark,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (potSummary.potAmountText.isNotEmpty()) {
                                Text(
                                    text = potSummary.potAmountText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoreTextDark,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GamerResultCard(
    index: Int,
    gamer: Gamer,
) {
    val won = stringResource(Res.string.won)
    val account = gamer.account

    val (badgeBg, badgeText) = when {
        account > 0 -> ScoreSoftPinkBg to ScorePrimaryRed
        account < 0 -> ResultSoftBlueBg to Blue
        else -> ScoreDisabledBadgeBg to ScoreSubtleGray
    }
    val statusText = when {
        account > 0 -> stringResource(Res.string.result_badge_net_gain)
        account < 0 -> stringResource(Res.string.result_badge_net_loss)
        else -> stringResource(Res.string.result_badge_even)
    }

    val validCalculates = remember(gamer.calculate) {
        gamer.calculate.filter { it.account != 0 }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerIndexBadge(
                        index = index,
                        containerColor = badgeBg,
                        textColor = badgeText,
                        size = 28.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = gamer.name,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (account == 0 && validCalculates.isEmpty()) {
                            ScoreMutedText
                        } else {
                            ScoreTextDark
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPillBadge(
                        text = statusText,
                        backgroundColor = badgeBg,
                        textColor = badgeText,
                        borderColor = when {
                            account > 0 -> ScoreSoftPinkBorder
                            account < 0 -> ResultSoftBlueBorder
                            else -> ScoreBorderNeutral
                        },
                        fontSize = 10.5.sp,
                        horizontalPadding = 7.dp,
                        verticalPadding = 2.dp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val sign = if (account > 0) "+" else ""
                    Text(
                        text = "$sign${account.separateComma()}$won",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (account == 0) ScoreSubtleGray else account.getMoneyColor(),
                        maxLines = 1,
                        softWrap = false
                    )
                    if (account == 0 && validCalculates.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.result_no_transfer),
                            fontSize = 10.5.sp,
                            color = ScoreSubtleGray
                        )
                    }
                }
            }

            if (validCalculates.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = ScoreCardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                TransferRowsList(validCalculates = validCalculates, won = won)
            }
        }
    }
}

@Composable
internal fun TransferRowsList(
    validCalculates: List<Target>,
    won: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        validCalculates.forEach { target ->
            val isReceive = target.account > 0
            val actionBadgeText = if (isReceive) {
                stringResource(Res.string.result_transfer_receive_badge)
            } else {
                stringResource(Res.string.result_transfer_send_badge)
            }
            val actionBg = if (isReceive) ScoreSoftPinkBg else ResultSoftBlueBg
            val actionColor = if (isReceive) ScorePrimaryRed else Blue
            val signedAmount = if (isReceive) {
                "+${abs(target.account.toLong()).separateComma()}$won"
            } else {
                "-${abs(target.account.toLong()).separateComma()}$won"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = target.name,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ScoreTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusPillBadge(
                        text = actionBadgeText,
                        backgroundColor = actionBg,
                        textColor = actionColor,
                        fontSize = 10.5.sp,
                        horizontalPadding = 6.dp,
                        verticalPadding = 2.dp
                    )
                }
                Text(
                    text = signedAmount,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = target.account.getMoneyColor(),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
