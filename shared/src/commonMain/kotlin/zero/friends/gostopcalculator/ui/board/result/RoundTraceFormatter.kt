package zero.friends.gostopcalculator.ui.board.result

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import me.tatarka.inject.annotations.Inject
import zero.friends.domain.model.CalculationFactors
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.RoundTrace
import zero.friends.domain.model.RoundTraceTerm
import zero.friends.domain.model.TraceTag
import zero.friends.gostopcalculator.util.getMoneyColor
import zero.friends.gostopcalculator.util.separateComma
import kotlin.math.abs

@Immutable
@Inject
class RoundTraceFormatter {

    override fun equals(other: Any?): Boolean = other is RoundTraceFormatter

    override fun hashCode(): Int = this::class.hashCode()

    data class TraceTexts(
        val baseScoreTitle: String,
        val baseLabel: String,
        val pointUnit: String,
        val goUnit: String,
        val bakUnit: String,
        val wonUnit: String,
        val personUnit: String,
        val fuckName: String,
        val firstDdadakName: String,
        val sellName: String,
        val winnerLabel: String,
        val loserLabel: String,
        val sellerRoleLabel: String,
        val threeFuckLabel: String,
        val peaBakLabel: String,
        val lightBakLabel: String,
        val mongBakLabel: String,
        val goBakLabel: String,
        val goBakExemptLabel: String = "Go-bak Exempt",
        val selfBaseLossFormat: String = "Own base: %1\$s",
        val goBakCoverFormat: String = "%1\$s Go-bak cover",
        val goBakExemptFormulaFormat: String = "Exempted (%1\$s Go-bak)",
        val firstFuckName: String = "First Ppeok",
        val secondFuckName: String = "Double Ppeok",
        val threeFuckBanner: String = "Triple Ppeok Instant Win (All Players Pay)",
        val basePotNoGoFormat: String = "Base %1\$dpts × %2\$s",
        val basePotWithGoFormat: String = "(Base %1\$dpts + %2\$dGo) × %3\$s",
        val basePotWithGoMultFormat: String = "(Base %1\$dpts + %2\$dGo) × %3\$s × %4\$dx(%2\$dGo)",
        val breakdownRoundWin: String = "Round Win",
        val breakdownRoundWinGoBakFormat: String = "Round Win (%1\$s Go-bak solo)",
        val breakdownOwnBaseFormat: String = "Own base (%1\$s)",
        val breakdownOwnBaseMultFormat: String = "Own base (%1\$s × %2\$dx)",
        val breakdownGoBakCoverFormat: String = "⚡ %1\$s Go-bak cover (%2\$dx)",
        val breakdownGoBakExemptFormat: String = "Base score exempted (%1\$s Go-bak)",
        val breakdownBonusPerPlayerFormat: String = "%1\$s bonus (%2\$s × %3\$d)",
        val breakdownSellPayFormat: String = "Sell Brights paid (%1\$s)",
        val sellerBadgeCardsFormat: String = "Seller · %1\$d",
        val sellerFormulaCardsFormat: String = "%1\$d cards × %2\$s × %3\$d",
        val sellerReceiveEachFormat: String = "+%1\$s each from %2\$d players",
        val shakeName: String = "Shake",
        val bombName: String = "Bomb",
        val nagariName: String = "Nagari",
        val nagariStreakLabelFormat: String = "Nagari %1\$dx",
        val basePotSpecialMultFormat: String = "%1\$s × %2\$dx(%3\$s)",
    )

    data class RoundBasePotSummary(
        val isThreeFuck: Boolean,
        val formulaText: String,
        val potAmountText: String,
    )

    enum class BreakdownRowTone {
        WIN,
        GO_BAK_COVER,
        EXEMPT,
        BONUS_POSITIVE,
        LOSS_DEFAULT,
    }

    data class DetailBreakdownRow(
        val label: String,
        val amountText: String,
        val amountValue: Int,
        val tone: BreakdownRowTone,
    )

    data class DetailSellerSummary(
        val badgeText: String,
        val formulaText: String,
        val receiveEachText: String,
    )

    data class TraceLine(
        val title: String,
        val formula: AnnotatedString,
        val amount: AnnotatedString
    )

    fun toLines(
        terms: List<RoundTraceTerm>,
        texts: TraceTexts
    ): List<TraceLine> {
        return terms
            .filter { term ->
                term.amount != 0 ||
                    term.factors.fuckAmount != 0 ||
                    term.factors.ddadakAmount != 0 ||
                    term.factors.sellAmount != 0 ||
                    term.factors.goBakExemptedAmount != 0
            }
            .map { term ->
                TraceLine(
                    title = formatTitle(term, texts),
                    formula = buildFormula(term.factors, term.amount, texts),
                    amount = buildAmount(term.amount, texts)
                )
            }
    }

    private fun formatTitle(term: RoundTraceTerm, texts: TraceTexts): String {
        if (term.playerName.isEmpty()) return term.label
        if (term.traceTags.isEmpty()) return term.playerName
        val roleText = term.traceTags.joinToString(separator = ", ") { tag ->
            when (tag) {
                TraceTag.THREE_FUCK -> texts.threeFuckLabel
                TraceTag.WINNER -> texts.winnerLabel
                TraceTag.SELLER -> texts.sellerRoleLabel
                TraceTag.LOSER -> texts.loserLabel
                TraceTag.PEA_BAK -> texts.peaBakLabel
                TraceTag.LIGHT_BAK -> texts.lightBakLabel
                TraceTag.MONG_BAK -> texts.mongBakLabel
                TraceTag.GO_BAK -> texts.goBakLabel
                TraceTag.GO_BAK_EXEMPT -> texts.goBakExemptLabel
            }
        }
        return "${term.playerName}\n($roleText)"
    }

    private fun buildFormula(
        factors: CalculationFactors,
        totalAmount: Int,
        texts: TraceTexts
    ): AnnotatedString {
        if (factors.isSeller) {
            return buildSellerFormula(factors, totalAmount, texts)
        }
        if (factors.goBakExemptedAmount != 0) {
            return buildGoBakExemptFormula(factors, totalAmount, texts)
        }
        if (factors.goBakCoveredAmount != 0 || factors.coveredLosers.isNotEmpty()) {
            return buildGoBakSoloPayerFormula(factors, totalAmount, texts)
        }
        return buildDefaultFormula(factors, totalAmount, texts)
    }

    private fun buildGoBakSoloPayerFormula(
        factors: CalculationFactors,
        totalAmount: Int,
        texts: TraceTexts,
    ): AnnotatedString {
        val divider = factors.receiverCount.coerceAtLeast(1)
        return buildAnnotatedString {
            appendBaseMultiplierFormula(factors, texts)
            if (length > 0) append("\n")
            val selfLossText = "${formatTraceNumber(factors.selfBaseLoss)}${texts.wonUnit}"
            append("  ➡️ ${texts.selfBaseLossFormat.replace("%1\$s", selfLossText)}")

            factors.coveredLosers.filter { it.amount != 0 }.forEach { covered ->
                append("\n")
                val coverLabel = texts.goBakCoverFormat.replace("%1\$s", covered.playerName)
                append("${formatTraceSigned(covered.amount)}${texts.wonUnit} ($coverLabel)")
            }

            appendAuxiliaryFactors(factors, divider, texts)

            append("\n  ➡️ ")
            pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
            append("= ${formatTraceNumber(totalAmount)}${texts.wonUnit}")
            pop()
        }
    }

    private fun buildGoBakExemptFormula(
        factors: CalculationFactors,
        totalAmount: Int,
        texts: TraceTexts,
    ): AnnotatedString {
        val divider = factors.receiverCount.coerceAtLeast(1)
        val hasAux = factors.fuckAmount != 0 || factors.ddadakAmount != 0 || factors.sellAmount != 0
        return buildAnnotatedString {
            appendBaseMultiplierFormula(factors, texts)
            if (length > 0) append("\n")
            val exemptNote = texts.goBakExemptFormulaFormat.replace("%1\$s", factors.goBakPayerName)
            append("  ➡️ 0${texts.wonUnit} ($exemptNote)")

            if (hasAux) {
                appendAuxiliaryFactors(factors, divider, texts)
                append("\n  ➡️ ")
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append("= ${formatTraceNumber(totalAmount)}${texts.wonUnit}")
                pop()
            }
        }
    }

    private fun AnnotatedString.Builder.appendBaseMultiplierFormula(
        factors: CalculationFactors,
        texts: TraceTexts,
    ): Int {
        var partCount = 0
        val baseScorePart = mutableListOf<String>()
        val totalScore = factors.baseScore + factors.goCount
        if (totalScore > 0) {
            baseScorePart.add("(${texts.baseLabel} ${factors.baseScore}${texts.pointUnit} + ${factors.goCount}${texts.goUnit})")
            if (factors.scorePerPoint > 0) {
                baseScorePart.add("x ${formatTraceNumber(factors.scorePerPoint)}${texts.wonUnit}")
            }
        }
        if (baseScorePart.isNotEmpty()) {
            append(baseScorePart.joinToString(" "))
            partCount++
        }
        if (totalScore > 0) {
            if (factors.goCount >= 3) {
                if (length > 0) append("\n")
                append("x 2${(factors.goCount - 2).toSuperscript()}(${factors.goCount}${texts.goUnit})")
                partCount++
            }
            val specialTotal = factors.shakeCount.coerceAtLeast(0) +
                factors.bombCount.coerceAtLeast(0) +
                factors.nagariCount.coerceAtLeast(0)
            if (specialTotal > 0) {
                val specialLabel = buildTraceSpecialLabel(
                    shakeCount = factors.shakeCount,
                    bombCount = factors.bombCount,
                    texts = texts,
                    nagariCount = factors.nagariCount,
                )
                if (length > 0) append("\n")
                append("x 2${specialTotal.toSuperscript()}($specialLabel)")
                partCount++
            }
            if (factors.bakCount > 0) {
                if (length > 0) append("\n")
                append("x 2${factors.bakCount.toSuperscript()}(${factors.bakCount}${texts.bakUnit})")
                partCount++
            }
        }
        return partCount
    }

    private fun AnnotatedString.Builder.appendAuxiliaryFactors(
        factors: CalculationFactors,
        divider: Int,
        texts: TraceTexts,
    ): Int {
        var auxCount = 0
        if (factors.fuckAmount != 0) {
            if (length > 0) append("\n")
            append("${formatTraceSigned(factors.fuckAmount / divider)}${texts.wonUnit} (${texts.fuckName})")
            auxCount++
        }
        if (factors.ddadakAmount != 0) {
            if (length > 0) append("\n")
            append("${formatTraceSigned(factors.ddadakAmount / divider)}${texts.wonUnit} (${texts.firstDdadakName})")
            auxCount++
        }
        if (factors.sellAmount != 0) {
            if (length > 0) append("\n")
            append("${formatTraceSigned(factors.sellAmount / divider)}${texts.wonUnit} (${texts.sellName})")
            auxCount++
        }
        return auxCount
    }

    private fun buildSellerFormula(
        factors: CalculationFactors,
        totalAmount: Int,
        texts: TraceTexts
    ): AnnotatedString {
        val loserAmount = totalAmount - factors.sellAmount
        val sellAmountPerBuyer = factors.sellAmount / factors.receiverCount.coerceAtLeast(1)

        return buildAnnotatedString {
            if (loserAmount != 0) {
                val tempFactors = factors.copy(sellAmount = 0)
                append(buildDefaultFormula(tempFactors, loserAmount, texts))
                append("\n")
            }

            append("${formatTraceNumber(sellAmountPerBuyer)}${texts.wonUnit} x ${factors.receiverCount}${texts.personUnit} (${texts.sellName})")

            if (loserAmount != 0) {
                append("\n  ➡️ ")
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append("= ${formatTraceNumber(totalAmount)}${texts.wonUnit}")
                pop()
            }
        }
    }

    private fun buildDefaultFormula(
        factors: CalculationFactors,
        totalAmount: Int,
        texts: TraceTexts
    ): AnnotatedString {
        val divider = factors.receiverCount.coerceAtLeast(1)

        return buildAnnotatedString {
            var partCount = appendBaseMultiplierFormula(factors, texts)
            partCount += appendAuxiliaryFactors(factors, divider, texts)

            val intermediateAmount = totalAmount / divider
            if (partCount > 1) {
                append("\n  ➡️ ")
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append("= ${formatTraceNumber(intermediateAmount)}${texts.wonUnit}")
                pop()
            }

            if (factors.receiverCount > 1) {
                if (length > 0) append("\n")
                append("  ➡️ ${formatTraceNumber(intermediateAmount)}${texts.wonUnit} x ${factors.receiverCount}${texts.personUnit} ")
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append("= ${formatTraceNumber(totalAmount)}${texts.wonUnit}")
                pop()
            }
        }
    }

    private fun Int.toSuperscript(): String {
        if (this <= 1) return ""
        return toString().map {
            when (it) {
                '0' -> '⁰'
                '1' -> '¹'
                '2' -> '²'
                '3' -> '³'
                '4' -> '⁴'
                '5' -> '⁵'
                '6' -> '⁶'
                '7' -> '⁷'
                '8' -> '⁸'
                '9' -> '⁹'
                else -> it
            }
        }.joinToString("")
    }

    fun toRoundBasePotSummary(
        trace: RoundTrace,
        texts: TraceTexts,
    ): RoundBasePotSummary? = buildRoundBasePotSummary(trace, texts)

    fun toDetailSellerSummary(
        term: RoundTraceTerm?,
        gamer: Gamer?,
        texts: TraceTexts,
    ): DetailSellerSummary? = buildDetailSellerSummary(term, gamer, texts)

    fun toDetailCardBreakdown(
        term: RoundTraceTerm,
        gamer: Gamer?,
        trace: RoundTrace?,
        texts: TraceTexts,
        gamers: List<Gamer> = emptyList(),
    ): List<DetailBreakdownRow> = buildDetailCardBreakdown(term, gamer, trace, texts, gamers)

    fun formatAmount(value: Int, texts: TraceTexts): AnnotatedString = buildAmount(value, texts)

    private fun buildAmount(value: Int, texts: TraceTexts): AnnotatedString {
        val sign = when {
            value > 0 -> "+"
            value < 0 -> "-"
            else -> ""
        }
        val amount = abs(value.toLong()).separateComma()
        val color = value.getMoneyColor()

        return buildAnnotatedString {
            pushStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold))
            append("$sign${amount}${texts.wonUnit}")
            pop()
        }
    }
}

internal fun buildTraceSpecialLabel(
    shakeCount: Int,
    bombCount: Int,
    texts: RoundTraceFormatter.TraceTexts,
    nagariCount: Int = 0,
): String {
    return buildList {
        if (nagariCount == 1) {
            add(texts.nagariName)
        } else if (nagariCount >= 2) {
            add(texts.nagariStreakLabelFormat.replace("%1\$d", nagariCount.toString()))
        }
        if (shakeCount > 0) add(texts.shakeName)
        if (bombCount > 0) add(texts.bombName)
    }.joinToString("·")
}

internal fun formatTraceNumber(value: Number): String {
    return value.toLong().separateComma()
}

private fun formatTraceSigned(value: Int): String {
    val sign = if (value >= 0) "+" else "-"
    return "$sign ${formatTraceNumber(abs(value.toLong()))}"
}

internal fun formatTraceSignedPlain(value: Int, texts: RoundTraceFormatter.TraceTexts): String {
    val sign = when {
        value > 0 -> "+"
        value < 0 -> "-"
        else -> ""
    }
    val amount = abs(value.toLong()).separateComma()
    return "$sign$amount${texts.wonUnit}"
}
