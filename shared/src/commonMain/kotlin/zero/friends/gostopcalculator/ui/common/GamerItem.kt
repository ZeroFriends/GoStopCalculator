package zero.friends.gostopcalculator.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.LoserOption
import zero.friends.domain.model.ScoreOption
import zero.friends.domain.usecase.calculate.calculateNagariMultiplier
import zero.friends.domain.usecase.calculate.calculateShakeBombMultiplier
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.nagari_label
import zero.friends.gostopcalculator.shared.generated.resources.nagari_streak_chip_format
import zero.friends.gostopcalculator.shared.generated.resources.result_chip_go_format
import zero.friends.gostopcalculator.shared.generated.resources.result_chip_special_x2_format
import zero.friends.gostopcalculator.shared.generated.resources.result_seller_badge_cards_format
import zero.friends.gostopcalculator.shared.generated.resources.rule_bomb
import zero.friends.gostopcalculator.shared.generated.resources.rule_seller_role
import zero.friends.gostopcalculator.shared.generated.resources.rule_shake
import zero.friends.gostopcalculator.shared.generated.resources.rule_winner
import zero.friends.gostopcalculator.shared.generated.resources.trace_go_bak_exempt_tag
import zero.friends.gostopcalculator.shared.generated.resources.winner_multiplier_count_format
import zero.friends.gostopcalculator.shared.generated.resources.won
import zero.friends.gostopcalculator.theme.Blue
import zero.friends.gostopcalculator.ui.board.score.common.PlayerIndexBadge
import zero.friends.gostopcalculator.ui.board.score.common.ResultAmberAccent
import zero.friends.gostopcalculator.ui.board.score.common.ResultAmberBadgeBg
import zero.friends.gostopcalculator.ui.board.score.common.ResultAmberBorder
import zero.friends.gostopcalculator.ui.board.score.common.ResultAmberCardBg
import zero.friends.gostopcalculator.ui.board.score.common.ResultGoBakRed
import zero.friends.gostopcalculator.ui.board.score.common.ResultSoftBlueBg
import zero.friends.gostopcalculator.ui.board.score.common.ResultWinnerInsetBg
import zero.friends.gostopcalculator.ui.board.score.common.ResultWinnerInsetBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDisabledBadgeBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSubtleGray
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge
import zero.friends.gostopcalculator.util.getMoneyColor
import zero.friends.gostopcalculator.util.localizedName
import zero.friends.gostopcalculator.util.separateComma

@Composable
fun GamerItem(
    modifier: Modifier = Modifier,
    index: Int,
    gamer: Gamer,
    isWinner: Boolean = gamer.winnerOption != null || ScoreOption.ThreeFuck in gamer.scoreOption,
    isSeller: Boolean = !isWinner && gamer.sellerOption != null,
    isGoBakExempt: Boolean = false,
) {
    val account = gamer.account
    val won = stringResource(Res.string.won)
    val accountText = remember(account, won) {
        if (account > 0) "+${account.separateComma()}$won" else "${account.separateComma()}$won"
    }

    val rowBackground = when {
        isWinner -> ResultWinnerInsetBg
        isSeller -> ResultAmberCardBg
        else -> Color.White
    }
    val rowBorder = when {
        isWinner -> BorderStroke(1.dp, ResultWinnerInsetBorder)
        isSeller -> BorderStroke(1.dp, ResultAmberBorder)
        else -> BorderStroke(1.dp, ScoreCardBorder)
    }
    val (indexBg, indexText) = when {
        isWinner -> ScorePrimaryRed to Color.White
        isSeller -> ResultAmberBadgeBg to ResultAmberAccent
        account > 0 -> ScoreSoftPinkBg to ScorePrimaryRed
        account < 0 -> ResultSoftBlueBg to Blue
        else -> ScoreDisabledBadgeBg to ScoreSubtleGray
    }
    val amountColor = when {
        account == 0 -> ScoreSubtleGray
        isSeller && account > 0 -> ResultAmberAccent
        isWinner && account > 0 -> ScorePrimaryRed
        else -> account.getMoneyColor()
    }

    val subline = buildGamerSubline(
        gamer = gamer,
        isWinner = isWinner,
        isSeller = isSeller,
        isGoBakExempt = isGoBakExempt,
    )

    val nameColor = when {
        isWinner || isSeller -> ScoreTextDark
        account == 0 && subline == null -> ScoreMutedText
        else -> ScoreTextDark
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(12.dp),
        color = rowBackground,
        border = rowBorder,
        elevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlayerIndexBadge(
                    index = index,
                    containerColor = indexBg,
                    textColor = indexText,
                    size = 24.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = gamer.name,
                            fontSize = 13.5.sp,
                            fontWeight = when {
                                isWinner -> FontWeight.Bold
                                isSeller -> FontWeight.SemiBold
                                else -> FontWeight.Medium
                            },
                            color = nameColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        when {
                            isWinner -> {
                                StatusPillBadge(
                                    text = stringResource(Res.string.rule_winner),
                                    backgroundColor = ScorePrimaryRed,
                                    textColor = Color.White,
                                    fontSize = 10.sp,
                                    horizontalPadding = 6.dp,
                                    verticalPadding = 2.dp,
                                )
                            }
                            isSeller -> {
                                val sellerLabel = if (gamer.score > 0) {
                                    stringResource(Res.string.result_seller_badge_cards_format, gamer.score)
                                } else {
                                    stringResource(Res.string.rule_seller_role)
                                }
                                StatusPillBadge(
                                    text = sellerLabel,
                                    backgroundColor = ResultAmberBadgeBg,
                                    textColor = ResultAmberAccent,
                                    borderColor = ResultAmberBorder,
                                    fontSize = 10.sp,
                                    horizontalPadding = 6.dp,
                                    verticalPadding = 2.dp,
                                )
                            }
                        }
                    }

                    if (subline != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subline,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = ScoreMutedText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Text(
                text = accountText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun buildGamerSubline(
    gamer: Gamer,
    isWinner: Boolean,
    isSeller: Boolean,
    isGoBakExempt: Boolean,
): AnnotatedString? {
    if (isSeller) return null

    if (isWinner) {
        val parts = mutableListOf<String>()
        if (gamer.go > 0) {
            parts.add(stringResource(Res.string.result_chip_go_format, gamer.go))
        }
        if (gamer.nagariCount > 0) {
            val nagariMult = calculateNagariMultiplier(gamer.nagariCount)
            parts.add(
                if (gamer.nagariCount == 1) {
                    stringResource(
                        Res.string.result_chip_special_x2_format,
                        stringResource(Res.string.nagari_label),
                    )
                } else {
                    stringResource(Res.string.nagari_streak_chip_format, gamer.nagariCount, nagariMult)
                }
            )
        }
        if (gamer.shakeCount > 0) {
            val shakeName = stringResource(Res.string.rule_shake)
            parts.add(
                if (gamer.shakeCount == 1) {
                    shakeName
                } else {
                    stringResource(
                        Res.string.winner_multiplier_count_format,
                        shakeName,
                        gamer.shakeCount,
                        calculateShakeBombMultiplier(gamer.shakeCount, 0),
                    )
                }
            )
        }
        if (gamer.bombCount > 0) {
            val bombName = stringResource(Res.string.rule_bomb)
            parts.add(
                if (gamer.bombCount == 1) {
                    bombName
                } else {
                    stringResource(
                        Res.string.winner_multiplier_count_format,
                        bombName,
                        gamer.bombCount,
                        calculateShakeBombMultiplier(0, gamer.bombCount),
                    )
                }
            )
        }
        gamer.scoreOption.forEach { option ->
            parts.add(option.localizedName())
        }
        if (parts.isEmpty()) return null
        return AnnotatedString(parts.joinToString(" · "))
    }

    val scoreLabels = gamer.scoreOption.map { it.localizedName() }
    val loserOptionsSorted = gamer.loserOption.sortedBy { it.ordinal }
    val exemptTag = if (isGoBakExempt) stringResource(Res.string.trace_go_bak_exempt_tag) else null

    if (scoreLabels.isEmpty() && loserOptionsSorted.isEmpty() && exemptTag == null) {
        return null
    }

    val loserLabels = loserOptionsSorted.map { opt ->
        opt to opt.localizedName().replace(" ", "")
    }

    return buildAnnotatedString {
        var hasContent = false
        fun appendSeparatorIfNeeded() {
            if (hasContent) append(" · ")
            hasContent = true
        }

        scoreLabels.forEach { label ->
            appendSeparatorIfNeeded()
            append(label)
        }
        loserLabels.forEach { (option, label) ->
            appendSeparatorIfNeeded()
            if (option == LoserOption.GoBak) {
                withStyle(
                    SpanStyle(
                        color = ResultGoBakRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                ) {
                    append(label)
                }
            } else {
                append(label)
            }
        }
        if (exemptTag != null) {
            appendSeparatorIfNeeded()
            append(exemptTag)
        }
    }
}
