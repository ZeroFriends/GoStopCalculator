package zero.friends.gostopcalculator.ui.board.result

import zero.friends.domain.model.CalculationFactors
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.RoundTrace
import zero.friends.domain.model.RoundTraceTerm
import zero.friends.domain.model.ScoreOption
import zero.friends.domain.model.TraceTag
import zero.friends.domain.usecase.calculate.calculateMaxPerLoser
import zero.friends.domain.usecase.calculate.calculateShakeBombMultiplier
import kotlin.math.abs

internal fun buildRoundBasePotSummary(
    trace: RoundTrace,
    texts: RoundTraceFormatter.TraceTexts,
): RoundTraceFormatter.RoundBasePotSummary? {
    val winnerTerm = trace.terms.firstOrNull { it.gamerId == trace.winnerId }
    val isInstantThreeFuck = winnerTerm != null &&
        TraceTag.THREE_FUCK in winnerTerm.traceTags &&
        trace.terms.all { term ->
            term.factors.isSeller ||
                (term.amount.toLong() - term.factors.fuckAmount - term.factors.ddadakAmount - term.factors.sellAmount) == 0L
        }
    if (isInstantThreeFuck) {
        return RoundTraceFormatter.RoundBasePotSummary(
            isThreeFuck = true,
            formulaText = texts.threeFuckBanner,
            potAmountText = "",
        )
    }

    val refFactors = trace.terms
        .firstOrNull { !it.factors.isSeller && it.factors.baseScore > 0 }?.factors
        ?: trace.terms.firstOrNull { !it.factors.isSeller }?.factors
        ?: return null

    if (refFactors.baseScore == 0 && refFactors.goCount == 0) {
        return null
    }

    val perPointStr = "${formatTraceNumber(refFactors.scorePerPoint)}${texts.wonUnit}"
    val goCount = refFactors.goCount
    val loserCount = resolveLoserCount(trace)
    val basePot = calculateBasePotAmount(refFactors, loserCount)
    val baseFormula = when {
        goCount <= 0 -> texts.basePotNoGoFormat
            .replace("%1\$d", refFactors.baseScore.toString())
            .replace("%2\$s", perPointStr)
        goCount < 3 -> texts.basePotWithGoFormat
            .replace("%2\$d", goCount.toString())
            .replace("%3\$s", perPointStr)
            .replace("%1\$d", refFactors.baseScore.toString())
        else -> {
            val goMult = 1L shl (goCount - 2).coerceAtMost(30)
            texts.basePotWithGoMultFormat
                .replace("%4\$d", goMult.toString())
                .replace("%2\$d", goCount.toString())
                .replace("%3\$s", perPointStr)
                .replace("%1\$d", refFactors.baseScore.toString())
        }
    }
    val specialMult = calculateShakeBombMultiplier(refFactors.shakeCount, refFactors.bombCount, refFactors.nagariCount)
    val formulaText = if (specialMult > 1) {
        val specialLabel = buildTraceSpecialLabel(refFactors.shakeCount, refFactors.bombCount, texts, refFactors.nagariCount)
        texts.basePotSpecialMultFormat
            .replace("%3\$s", specialLabel)
            .replace("%2\$d", specialMult.toString())
            .replace("%1\$s", baseFormula)
    } else {
        baseFormula
    }
    return RoundTraceFormatter.RoundBasePotSummary(
        isThreeFuck = false,
        formulaText = formulaText,
        potAmountText = "${formatTraceNumber(basePot)}${texts.wonUnit}",
    )
}

internal fun buildDetailSellerSummary(
    term: RoundTraceTerm?,
    gamer: Gamer?,
    texts: RoundTraceFormatter.TraceTexts,
): RoundTraceFormatter.DetailSellerSummary? {
    if (term == null || !term.factors.isSeller) return null
    val cards = gamer?.score ?: 0
    val badgeText = if (cards > 0) {
        texts.sellerBadgeCardsFormat.replace("%1\$d", cards.toString())
    } else {
        texts.sellerRoleLabel
    }
    val buyerCount = term.factors.receiverCount.coerceAtLeast(1)
    val sellAmountPerBuyer = term.factors.sellAmount.toLong() / buyerCount
    val absPerBuyer = abs(sellAmountPerBuyer)
    val unitPrice = if (cards > 0) absPerBuyer / cards else 0L
    val formulaText = if (cards > 0 && unitPrice > 0L) {
        texts.sellerFormulaCardsFormat
            .replace("%3\$d", buyerCount.toString())
            .replace("%2\$s", "${formatTraceNumber(unitPrice)}${texts.wonUnit}")
            .replace("%1\$d", cards.toString())
    } else {
        "${formatTraceNumber(absPerBuyer)}${texts.wonUnit} × $buyerCount${texts.personUnit}"
    }
    val receiveEachText = texts.sellerReceiveEachFormat
        .replace("%2\$d", buyerCount.toString())
        .replace("%1\$s", "${formatTraceNumber(absPerBuyer)}${texts.wonUnit}")
    return RoundTraceFormatter.DetailSellerSummary(
        badgeText = badgeText,
        formulaText = formulaText,
        receiveEachText = receiveEachText,
    )
}

internal fun buildDetailCardBreakdown(
    term: RoundTraceTerm,
    gamer: Gamer?,
    trace: RoundTrace?,
    texts: RoundTraceFormatter.TraceTexts,
    gamers: List<Gamer> = emptyList(),
): List<RoundTraceFormatter.DetailBreakdownRow> {
    if (term.factors.isSeller) {
        val nonSellNet = (term.amount.toLong() - term.factors.sellAmount.toLong()).toInt()
        if (nonSellNet == 0) return emptyList()
        val normalizedTerm = term.copy(
            amount = nonSellNet,
            factors = term.factors.copy(isSeller = false, sellAmount = 0),
        )
        return buildDetailCardBreakdown(normalizedTerm, gamer, trace, texts, gamers)
    }

    val isWinner = (trace != null && term.gamerId == trace.winnerId) ||
        TraceTag.WINNER in term.traceTags
    val fuckLabel = if (term.factors.fuckAmount != 0) {
        resolveFuckLabel(gamer, term, trace, gamers, texts)
    } else {
        texts.fuckName
    }

    return if (isWinner) {
        buildWinnerBreakdownRows(term, trace, fuckLabel, texts)
    } else {
        buildLoserBreakdownRows(term, trace, fuckLabel, texts)
    }
}

private fun buildWinnerBreakdownRows(
    term: RoundTraceTerm,
    trace: RoundTrace?,
    fuckLabel: String,
    texts: RoundTraceFormatter.TraceTexts,
): List<RoundTraceFormatter.DetailBreakdownRow> {
    val rows = mutableListOf<RoundTraceFormatter.DetailBreakdownRow>()
    val factors = term.factors
    val baseAmount = (term.amount.toLong() - factors.fuckAmount - factors.ddadakAmount - factors.sellAmount).toInt()

    if (baseAmount != 0) {
        val goBakPayers = trace?.terms
            ?.filter { it.factors.coveredLosers.isNotEmpty() || it.factors.goBakCoveredAmount != 0 }
            .orEmpty()
        val label = if (goBakPayers.isNotEmpty()) {
            val payerNames = goBakPayers.joinToString(", ") { it.playerName.ifBlank { it.label } }
            texts.breakdownRoundWinGoBakFormat.replace("%1\$s", payerNames)
        } else {
            texts.breakdownRoundWin
        }
        rows.add(
            RoundTraceFormatter.DetailBreakdownRow(
                label = label,
                amountText = formatTraceSignedPlain(baseAmount, texts),
                amountValue = baseAmount,
                tone = RoundTraceFormatter.BreakdownRowTone.WIN,
            )
        )
    }

    when {
        factors.fuckAmount > 0 -> {
            val payerCount = payerCountFromTrace(trace, term.gamerId) { it.factors.fuckAmount < 0 }
            rows.add(buildBonusRow(fuckLabel, factors.fuckAmount, payerCount, factors.receiverCount, texts))
        }
        factors.fuckAmount < 0 -> rows.add(
            RoundTraceFormatter.DetailBreakdownRow(
                label = fuckLabel,
                amountText = formatTraceSignedPlain(factors.fuckAmount, texts),
                amountValue = factors.fuckAmount,
                tone = RoundTraceFormatter.BreakdownRowTone.LOSS_DEFAULT,
            )
        )
    }

    when {
        factors.ddadakAmount > 0 -> {
            val payerCount = payerCountFromTrace(trace, term.gamerId) { it.factors.ddadakAmount < 0 }
            rows.add(
                buildBonusRow(texts.firstDdadakName, factors.ddadakAmount, payerCount, factors.receiverCount, texts)
            )
        }
        factors.ddadakAmount < 0 -> rows.add(
            RoundTraceFormatter.DetailBreakdownRow(
                label = texts.firstDdadakName,
                amountText = formatTraceSignedPlain(factors.ddadakAmount, texts),
                amountValue = factors.ddadakAmount,
                tone = RoundTraceFormatter.BreakdownRowTone.LOSS_DEFAULT,
            )
        )
    }

    if (factors.sellAmount != 0) {
        val sellerNames = trace?.terms
            ?.filter { it.factors.isSeller }
            ?.map { it.playerName.ifBlank { it.label } }
            ?.filter { it.isNotBlank() }
            .orEmpty()
        val sellLabel = if (factors.sellAmount < 0 && sellerNames.isNotEmpty()) {
            texts.breakdownSellPayFormat.replace("%1\$s", sellerNames.joinToString(", "))
        } else {
            texts.sellName
        }
        rows.add(
            RoundTraceFormatter.DetailBreakdownRow(
                label = sellLabel,
                amountText = formatTraceSignedPlain(factors.sellAmount, texts),
                amountValue = factors.sellAmount,
                tone = if (factors.sellAmount > 0) {
                    RoundTraceFormatter.BreakdownRowTone.BONUS_POSITIVE
                } else {
                    RoundTraceFormatter.BreakdownRowTone.LOSS_DEFAULT
                },
            )
        )
    }

    return rows
}

private fun buildLoserBreakdownRows(
    term: RoundTraceTerm,
    trace: RoundTrace?,
    fuckLabel: String,
    texts: RoundTraceFormatter.TraceTexts,
): List<RoundTraceFormatter.DetailBreakdownRow> {
    val rows = mutableListOf<RoundTraceFormatter.DetailBreakdownRow>()
    val factors = term.factors
    val isGoBakExempt = TraceTag.GO_BAK_EXEMPT in term.traceTags || factors.goBakExemptedAmount != 0
    val isSoloGoBakPayer = factors.coveredLosers.isNotEmpty() || factors.goBakCoveredAmount != 0
    val loserCount = resolveLoserCount(trace)

    when {
        isGoBakExempt -> {
            val payerName = factors.goBakPayerName.ifBlank { texts.goBakLabel }
            rows.add(
                RoundTraceFormatter.DetailBreakdownRow(
                    label = texts.breakdownGoBakExemptFormat.replace("%1\$s", payerName),
                    amountText = "0${texts.wonUnit}",
                    amountValue = 0,
                    tone = RoundTraceFormatter.BreakdownRowTone.EXEMPT,
                )
            )
        }
        isSoloGoBakPayer -> {
            if (factors.selfBaseLoss != 0) {
                rows.add(buildOwnBaseRow(factors.selfBaseLoss, factors, loserCount, texts))
            }
            if (factors.coveredLosers.isNotEmpty()) {
                factors.coveredLosers.forEach { covered ->
                    val covMult = 1L shl covered.bakCount.coerceAtLeast(0).coerceAtMost(30)
                    rows.add(
                        RoundTraceFormatter.DetailBreakdownRow(
                            label = texts.breakdownGoBakCoverFormat
                                .replace("%2\$d", covMult.toString())
                                .replace("%1\$s", covered.playerName),
                            amountText = formatTraceSignedPlain(covered.amount, texts),
                            amountValue = covered.amount,
                            tone = RoundTraceFormatter.BreakdownRowTone.GO_BAK_COVER,
                        )
                    )
                }
            } else if (factors.goBakCoveredAmount != 0) {
                rows.add(
                    RoundTraceFormatter.DetailBreakdownRow(
                        label = texts.goBakLabel,
                        amountText = formatTraceSignedPlain(factors.goBakCoveredAmount, texts),
                        amountValue = factors.goBakCoveredAmount,
                        tone = RoundTraceFormatter.BreakdownRowTone.GO_BAK_COVER,
                    )
                )
            }
        }
        else -> {
            val auxSum = factors.fuckAmount.toLong() + factors.ddadakAmount.toLong() + factors.sellAmount.toLong()
            val baseLoss = (term.amount.toLong() - auxSum).toInt()
            if (baseLoss != 0) {
                rows.add(buildOwnBaseRow(baseLoss, factors, loserCount, texts))
            }
        }
    }

    if (factors.fuckAmount > 0) {
        val payerCount = payerCountFromTrace(trace, term.gamerId) { it.factors.fuckAmount < 0 }
        rows.add(buildBonusRow(fuckLabel, factors.fuckAmount, payerCount, factors.receiverCount, texts))
    }
    if (factors.ddadakAmount > 0) {
        val payerCount = payerCountFromTrace(trace, term.gamerId) { it.factors.ddadakAmount < 0 }
        rows.add(buildBonusRow(texts.firstDdadakName, factors.ddadakAmount, payerCount, factors.receiverCount, texts))
    }
    if (factors.sellAmount > 0) {
        val payerCount = payerCountFromTrace(trace, term.gamerId) { it.factors.sellAmount < 0 }
        rows.add(buildBonusRow(texts.sellName, factors.sellAmount, payerCount, factors.receiverCount, texts))
    }

    val feeParts = mutableListOf<String>()
    var feeTotal = 0L
    if (factors.fuckAmount < 0) {
        feeParts.add("$fuckLabel (${formatTraceSignedPlain(factors.fuckAmount, texts)})")
        feeTotal += factors.fuckAmount
    }
    if (factors.ddadakAmount < 0) {
        feeParts.add("${texts.firstDdadakName} (${formatTraceSignedPlain(factors.ddadakAmount, texts)})")
        feeTotal += factors.ddadakAmount
    }
    if (factors.sellAmount < 0) {
        feeParts.add("${texts.sellName} (${formatTraceSignedPlain(factors.sellAmount, texts)})")
        feeTotal += factors.sellAmount
    }
    if (feeParts.isNotEmpty()) {
        val feeTotalInt = feeTotal.toInt()
        rows.add(
            RoundTraceFormatter.DetailBreakdownRow(
                label = feeParts.joinToString(" · "),
                amountText = formatTraceSignedPlain(feeTotalInt, texts),
                amountValue = feeTotalInt,
                tone = RoundTraceFormatter.BreakdownRowTone.LOSS_DEFAULT,
            )
        )
    }

    return rows
}

private fun buildOwnBaseRow(
    amount: Int,
    factors: CalculationFactors,
    loserCount: Int,
    texts: RoundTraceFormatter.TraceTexts,
): RoundTraceFormatter.DetailBreakdownRow {
    val mult = 1L shl factors.bakCount.coerceAtLeast(0).coerceAtMost(30)
    val potPerLoser = calculateBasePotAmount(factors, loserCount)
    val potValue = if (potPerLoser > 0L) potPerLoser else abs(amount.toLong()) / mult.coerceAtLeast(1L)
    val potStr = "${formatTraceNumber(potValue)}${texts.wonUnit}"
    val label = if (mult > 1L) {
        texts.breakdownOwnBaseMultFormat
            .replace("%2\$d", mult.toString())
            .replace("%1\$s", potStr)
    } else {
        texts.breakdownOwnBaseFormat.replace("%1\$s", potStr)
    }
    return RoundTraceFormatter.DetailBreakdownRow(
        label = label,
        amountText = formatTraceSignedPlain(amount, texts),
        amountValue = amount,
        tone = RoundTraceFormatter.BreakdownRowTone.LOSS_DEFAULT,
    )
}

private fun buildBonusRow(
    bonusName: String,
    totalAmount: Int,
    tracedPayerCount: Int,
    fallbackReceiverCount: Int,
    texts: RoundTraceFormatter.TraceTexts,
): RoundTraceFormatter.DetailBreakdownRow {
    val payerCount = when {
        tracedPayerCount > 0 -> tracedPayerCount
        fallbackReceiverCount > 1 -> fallbackReceiverCount
        else -> 1
    }
    val perPayer = totalAmount.toLong() / payerCount
    val label = texts.breakdownBonusPerPlayerFormat
        .replace("%3\$d", payerCount.toString())
        .replace("%2\$s", "${formatTraceNumber(perPayer)}${texts.wonUnit}")
        .replace("%1\$s", bonusName)
    return RoundTraceFormatter.DetailBreakdownRow(
        label = label,
        amountText = formatTraceSignedPlain(totalAmount, texts),
        amountValue = totalAmount,
        tone = RoundTraceFormatter.BreakdownRowTone.BONUS_POSITIVE,
    )
}

private inline fun payerCountFromTrace(
    trace: RoundTrace?,
    receiverGamerId: Long,
    predicate: (RoundTraceTerm) -> Boolean,
): Int {
    if (trace == null) return 0
    return trace.terms.count { it.gamerId != receiverGamerId && !it.factors.isSeller && predicate(it) }
}

private fun resolveFuckLabel(
    gamer: Gamer?,
    term: RoundTraceTerm,
    trace: RoundTrace?,
    gamers: List<Gamer>,
    texts: RoundTraceFormatter.TraceTexts,
): String {
    val ownOptions = gamer?.scoreOption.orEmpty()
    if (term.factors.fuckAmount > 0) {
        return when {
            TraceTag.THREE_FUCK in term.traceTags || ScoreOption.ThreeFuck in ownOptions -> texts.threeFuckLabel
            ScoreOption.SecondFuck in ownOptions -> texts.secondFuckName
            ScoreOption.FirstFuck in ownOptions -> texts.firstFuckName
            else -> texts.fuckName
        }
    }
    val fuckEarners = trace?.terms
        ?.filter { it.factors.fuckAmount > 0 }
        .orEmpty()
    val fuckEarnerIds = fuckEarners.mapTo(mutableSetOf()) { it.gamerId }
    val relevantGamers = if (fuckEarnerIds.isNotEmpty()) {
        gamers.filter { it.id in fuckEarnerIds }
    } else {
        gamers
    }
    val earnerOptions = relevantGamers
        .asSequence()
        .flatMap { it.scoreOption.asSequence() }
        .filter {
            it == ScoreOption.FirstFuck || it == ScoreOption.SecondFuck || it == ScoreOption.ThreeFuck
        }
        .distinct()
        .toList()
    if (earnerOptions.isEmpty() && fuckEarners.isNotEmpty() && fuckEarners.all { TraceTag.THREE_FUCK in it.traceTags }) {
        return texts.threeFuckLabel
    }
    return when {
        earnerOptions.size == 1 && earnerOptions.first() == ScoreOption.ThreeFuck -> texts.threeFuckLabel
        earnerOptions.size == 1 && earnerOptions.first() == ScoreOption.SecondFuck -> texts.secondFuckName
        earnerOptions.size == 1 && earnerOptions.first() == ScoreOption.FirstFuck -> texts.firstFuckName
        else -> texts.fuckName
    }
}

private fun resolveLoserCount(trace: RoundTrace?): Int {
    if (trace == null) return 1
    return trace.terms.count { !it.factors.isSeller && it.gamerId != trace.winnerId }
        .coerceAtLeast(1)
}

private fun calculateBasePotAmount(
    factors: CalculationFactors,
    loserCount: Int = 1,
): Long {
    val rawBase = (factors.baseScore.toLong() + factors.goCount).coerceAtLeast(0L)
    if (rawBase == 0L || factors.scorePerPoint <= 0) return 0L
    val maxPerLoser = calculateMaxPerLoser(loserCount)
    val goMult = if (factors.goCount >= 3) 1L shl (factors.goCount - 2).coerceAtMost(30) else 1L
    val specialMult = calculateShakeBombMultiplier(factors.shakeCount, factors.bombCount, factors.nagariCount).toLong()
    val scorePts = factors.scorePerPoint.toLong()
    val withUnit = if (rawBase > maxPerLoser / scorePts) {
        maxPerLoser
    } else {
        rawBase * scorePts
    }
    val withGo = if (withUnit > maxPerLoser / goMult) {
        maxPerLoser
    } else {
        withUnit * goMult
    }
    return if (withGo > maxPerLoser / specialMult) {
        maxPerLoser
    } else {
        withGo * specialMult
    }
}
