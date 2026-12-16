package zero.friends.gostopcalculator.ui.board.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.LoserOption
import zero.friends.domain.usecase.calculate.calculateNagariMultiplier
import zero.friends.domain.usecase.calculate.calculateShakeBombMultiplier
import zero.friends.domain.usecase.calculate.effectiveBakOptions
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.nagari_label
import zero.friends.gostopcalculator.shared.generated.resources.nagari_streak_chip_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_header
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_winner_subtitle
import zero.friends.gostopcalculator.shared.generated.resources.result_chip_bak_x2_format
import zero.friends.gostopcalculator.shared.generated.resources.result_chip_go_format
import zero.friends.gostopcalculator.shared.generated.resources.result_chip_gobak_solo
import zero.friends.gostopcalculator.shared.generated.resources.result_chip_special_x2_format
import zero.friends.gostopcalculator.shared.generated.resources.result_no_transfer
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
import zero.friends.gostopcalculator.ui.board.score.common.ResultSoftBlueBorder
import zero.friends.gostopcalculator.ui.board.score.common.ResultWinnerInsetBg
import zero.friends.gostopcalculator.ui.board.score.common.ResultWinnerInsetBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreBorderNeutral
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDisabledBadgeBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMintBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMintText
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
import zero.friends.gostopcalculator.util.stringRes
import zero.friends.gostopcalculator.util.toRule

private val ResultGoBakRowBg = Color(0xFFFFF5F5)
private val ResultExemptInsetBg = Color(0xFFF3FBFA)
private val ResultExemptInsetBorder = Color(0xFFD1ECE9)

private data class DetailChipSpec(
    val text: String,
    val backgroundColor: Color,
    val textColor: Color,
    val borderColor: Color? = null,
    val contentDescription: String? = null,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DetailGamerCard(
    index: Int,
    gamer: Gamer,
    isWinner: Boolean,
    isSeller: Boolean,
    isGoBakExempt: Boolean,
    isSoloGoBakCoverage: Boolean,
    includeLegacyDoubleGoBak: Boolean,
    sellerSummary: RoundTraceFormatter.DetailSellerSummary?,
    breakdownRows: List<RoundTraceFormatter.DetailBreakdownRow>,
) {
    val won = stringResource(Res.string.won)
    val account = gamer.account
    val validCalculates = remember(gamer.calculate) {
        gamer.calculate
            .filter { it.account != 0 }
            .sortedBy { if (it.playerId > 0L) it.playerId else Long.MAX_VALUE }
    }

    val hasUniformSellerTransfersOnly = sellerSummary != null &&
        breakdownRows.isEmpty() &&
        validCalculates.isNotEmpty() &&
        validCalculates.all { it.account > 0 && it.account == validCalculates.first().account }
    val showTransfers = validCalculates.isNotEmpty() && !hasUniformSellerTransfersOnly

    val cardColor = if (isSeller) ResultAmberCardBg else Color.White
    val cardBorder = when {
        isWinner -> BorderStroke(1.5.dp, ScorePrimaryRed)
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
        else -> account.getMoneyColor()
    }

    val conditionChips = buildDetailChips(
        gamer = gamer,
        isWinner = isWinner,
        isSeller = isSeller,
        isGoBakExempt = isGoBakExempt,
        isSoloGoBakCoverage = isSoloGoBakCoverage,
        includeLegacyDoubleGoBak = includeLegacyDoubleGoBak,
    )
    val showInlineExemptOnRow1 = isGoBakExempt && !isWinner && !isSeller && conditionChips.isEmpty()
    val chipsForRow2 = if (showInlineExemptOnRow1 || !isGoBakExempt) {
        conditionChips
    } else {
        conditionChips + DetailChipSpec(
            text = stringResource(Res.string.trace_go_bak_exempt_tag),
            backgroundColor = ScoreMintBg,
            textColor = ScoreMintText,
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        border = cardBorder,
        elevation = if (isWinner) 3.dp else 2.dp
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
                        containerColor = indexBg,
                        textColor = indexText,
                        size = 28.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = gamer.name,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isWinner && !isSeller && account == 0 && validCalculates.isEmpty()) {
                            ScoreMutedText
                        } else {
                            ScoreTextDark
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val winnerRoleText = stringResource(Res.string.rule_winner)
                    when {
                        isWinner -> {
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPillBadge(
                                text = "🏆 $winnerRoleText",
                                backgroundColor = ScorePrimaryRed,
                                textColor = Color.White,
                                modifier = Modifier.clearAndSetSemantics {
                                    contentDescription = winnerRoleText
                                },
                                fontSize = 10.5.sp,
                                horizontalPadding = 8.dp,
                                verticalPadding = 3.dp
                            )
                        }
                        isSeller -> {
                            val fallbackSellerBadge = if (gamer.score > 0) {
                                stringResource(Res.string.result_seller_badge_cards_format, gamer.score)
                            } else {
                                stringResource(Res.string.rule_seller_role)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPillBadge(
                                text = sellerSummary?.badgeText ?: fallbackSellerBadge,
                                backgroundColor = ResultAmberBadgeBg,
                                textColor = ResultAmberAccent,
                                borderColor = ResultAmberBorder,
                                fontSize = 10.5.sp,
                                horizontalPadding = 8.dp,
                                verticalPadding = 3.dp
                            )
                        }
                        showInlineExemptOnRow1 -> {
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPillBadge(
                                text = stringResource(Res.string.trace_go_bak_exempt_tag),
                                backgroundColor = ScoreMintBg,
                                textColor = ScoreMintText,
                                fontSize = 10.5.sp,
                                horizontalPadding = 8.dp,
                                verticalPadding = 3.dp
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    val sign = if (account > 0) "+" else ""
                    Text(
                        text = "$sign${account.separateComma()}$won",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (account == 0 && validCalculates.isEmpty() && !isWinner && !isSeller) {
                        Text(
                            text = stringResource(Res.string.result_no_transfer),
                            fontSize = 10.5.sp,
                            color = ScoreSubtleGray
                        )
                    }
                }
            }

            if (chipsForRow2.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    chipsForRow2.forEach { chip ->
                        val chipModifier = chip.contentDescription?.let { desc ->
                            Modifier.clearAndSetSemantics { contentDescription = desc }
                        } ?: Modifier
                        StatusPillBadge(
                            text = chip.text,
                            backgroundColor = chip.backgroundColor,
                            textColor = chip.textColor,
                            modifier = chipModifier,
                            borderColor = chip.borderColor,
                            fontSize = 11.sp,
                            horizontalPadding = 8.dp,
                            verticalPadding = 3.dp
                        )
                    }
                }
            }

            if (sellerSummary != null) {
                Spacer(modifier = Modifier.height(10.dp))
                SellerBreakdownStrip(summary = sellerSummary)
            }

            if (breakdownRows.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                DetailBreakdownBox(
                    rows = breakdownRows,
                    isWinner = isWinner,
                    isGoBakExempt = isGoBakExempt,
                )
            }

            if (showTransfers) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = ScoreCardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                TransferRowsList(validCalculates = validCalculates, won = won)
            }
        }
    }
}

@Composable
private fun buildDetailChips(
    gamer: Gamer,
    isWinner: Boolean,
    isSeller: Boolean,
    isGoBakExempt: Boolean,
    isSoloGoBakCoverage: Boolean,
    includeLegacyDoubleGoBak: Boolean,
): List<DetailChipSpec> {
    if (isSeller) return emptyList()
    val chips = mutableListOf<DetailChipSpec>()

    if (isWinner) {
        if (gamer.nagariCount > 0) {
            val nagariMult = calculateNagariMultiplier(gamer.nagariCount)
            val nagariText = if (gamer.nagariCount == 1) {
                stringResource(Res.string.result_chip_special_x2_format, stringResource(Res.string.nagari_label))
            } else {
                stringResource(Res.string.nagari_streak_chip_format, gamer.nagariCount, nagariMult)
            }
            chips.add(
                DetailChipSpec(
                    text = nagariText,
                    backgroundColor = ScoreSoftPinkBg,
                    textColor = ScorePrimaryRed,
                    borderColor = ScoreSoftPinkBorder,
                )
            )
        }
        if (gamer.go > 0) {
            chips.add(
                DetailChipSpec(
                    text = stringResource(Res.string.result_chip_go_format, gamer.go),
                    backgroundColor = ScoreSoftPinkBg,
                    textColor = ScorePrimaryRed,
                    borderColor = ScoreSoftPinkBorder,
                )
            )
        }
        if (gamer.shakeCount > 0) {
            val shakeName = stringResource(Res.string.rule_shake)
            val shakeText = if (gamer.shakeCount == 1) {
                stringResource(Res.string.result_chip_special_x2_format, shakeName)
            } else {
                stringResource(
                    Res.string.winner_multiplier_count_format,
                    shakeName,
                    gamer.shakeCount,
                    calculateShakeBombMultiplier(gamer.shakeCount, 0),
                )
            }
            chips.add(
                DetailChipSpec(
                    text = shakeText,
                    backgroundColor = ScoreSoftPinkBg,
                    textColor = ScorePrimaryRed,
                    borderColor = ScoreSoftPinkBorder,
                )
            )
        }
        if (gamer.bombCount > 0) {
            val bombName = stringResource(Res.string.rule_bomb)
            val bombText = if (gamer.bombCount == 1) {
                stringResource(Res.string.result_chip_special_x2_format, bombName)
            } else {
                stringResource(
                    Res.string.winner_multiplier_count_format,
                    bombName,
                    gamer.bombCount,
                    calculateShakeBombMultiplier(0, gamer.bombCount),
                )
            }
            chips.add(
                DetailChipSpec(
                    text = bombText,
                    backgroundColor = ScoreSoftPinkBg,
                    textColor = ScorePrimaryRed,
                    borderColor = ScoreSoftPinkBorder,
                )
            )
        }
        gamer.scoreOption.forEach { opt ->
            chips.add(
                DetailChipSpec(
                    text = stringResource(opt.toRule().stringRes()),
                    backgroundColor = ScoreSoftPinkBg,
                    textColor = ScorePrimaryRed,
                    borderColor = ScoreSoftPinkBorder,
                )
            )
        }
        return chips
    }

    val hasGoBakOption = LoserOption.GoBak in gamer.loserOption
    val bakOptions = effectiveBakOptions(
        loserOptions = gamer.loserOption,
        loserCount = if (includeLegacyDoubleGoBak) 1 else 2,
    ).sortedBy { it.ordinal }

    bakOptions.forEach { opt ->
        chips.add(
            DetailChipSpec(
                text = stringResource(
                    Res.string.result_chip_bak_x2_format,
                    stringResource(opt.toRule().stringRes()).replace(" ", "")
                ),
                backgroundColor = ResultSoftBlueBg,
                textColor = Blue,
                borderColor = ResultSoftBlueBorder,
            )
        )
    }

    if (hasGoBakOption && isSoloGoBakCoverage && !isGoBakExempt) {
        val soloText = stringResource(Res.string.result_chip_gobak_solo)
        chips.add(
            DetailChipSpec(
                text = soloText,
                backgroundColor = ScoreSoftPinkBg,
                textColor = ResultGoBakRed,
                borderColor = ScoreSoftPinkBorder,
                contentDescription = soloText.removePrefix("⚡").trim(),
            )
        )
    }

    gamer.scoreOption.forEach { opt ->
        chips.add(
            DetailChipSpec(
                text = stringResource(opt.toRule().stringRes()),
                backgroundColor = ScoreSummaryCardBg,
                textColor = ScoreMutedText,
                borderColor = ScoreBorderNeutral,
            )
        )
    }

    return chips
}

@Composable
private fun SellerBreakdownStrip(
    summary: RoundTraceFormatter.DetailSellerSummary,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ResultAmberBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summary.formulaText,
                fontSize = 12.5.sp,
                color = ScoreMutedText,
                modifier = Modifier
                    .weight(0.46f)
                    .padding(end = 8.dp)
            )
            Text(
                text = summary.receiveEachText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = ResultAmberAccent,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.54f)
            )
        }
    }
}

@Composable
private fun DetailBreakdownBox(
    rows: List<RoundTraceFormatter.DetailBreakdownRow>,
    isWinner: Boolean,
    isGoBakExempt: Boolean,
) {
    val bgColor = when {
        isWinner -> ResultWinnerInsetBg
        isGoBakExempt -> ResultExemptInsetBg
        else -> ScoreSummaryCardBg
    }
    val borderColor = when {
        isWinner -> ResultWinnerInsetBorder
        isGoBakExempt -> ResultExemptInsetBorder
        else -> ScoreCardBorder
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isWinner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.result_breakdown_header),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScorePrimaryRed,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(Res.string.result_breakdown_winner_subtitle),
                        fontSize = 11.sp,
                        color = ScoreMutedText
                    )
                }
            }

            rows.forEach { row ->
                val amountColor = when (row.tone) {
                    RoundTraceFormatter.BreakdownRowTone.WIN,
                    RoundTraceFormatter.BreakdownRowTone.BONUS_POSITIVE -> ScorePrimaryRed
                    RoundTraceFormatter.BreakdownRowTone.GO_BAK_COVER -> ResultGoBakRed
                    RoundTraceFormatter.BreakdownRowTone.EXEMPT -> ScoreMintText
                    RoundTraceFormatter.BreakdownRowTone.LOSS_DEFAULT -> {
                        if (row.amountValue < 0) Blue else ScoreSubtleGray
                    }
                }
                val isCoverRow = row.tone == RoundTraceFormatter.BreakdownRowTone.GO_BAK_COVER
                val labelColor = if (isCoverRow) ResultGoBakRed else ScoreTextDark
                val labelWeight = if (isCoverRow) FontWeight.SemiBold else FontWeight.Medium

                if (isCoverRow) {
                    val cleanLabel = row.label.removePrefix("⚡").trim()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clearAndSetSemantics {
                                contentDescription = "$cleanLabel ${row.amountText}"
                            },
                        shape = RoundedCornerShape(8.dp),
                        color = ResultGoBakRowBg
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.label,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                fontWeight = labelWeight,
                                color = labelColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            )
                            Text(
                                text = row.amountText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = amountColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.label,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = labelWeight,
                            color = labelColor,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = row.amountText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = amountColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
