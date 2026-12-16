package zero.friends.gostopcalculator.ui.board.result

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.jetbrains.compose.resources.stringResource
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.bak_unit
import zero.friends.gostopcalculator.shared.generated.resources.base_label
import zero.friends.gostopcalculator.shared.generated.resources.go
import zero.friends.gostopcalculator.shared.generated.resources.nagari_label
import zero.friends.gostopcalculator.shared.generated.resources.nagari_streak_label_format
import zero.friends.gostopcalculator.shared.generated.resources.person_unit
import zero.friends.gostopcalculator.shared.generated.resources.point
import zero.friends.gostopcalculator.shared.generated.resources.result_base_pot_no_go_format
import zero.friends.gostopcalculator.shared.generated.resources.result_base_pot_special_mult_format
import zero.friends.gostopcalculator.shared.generated.resources.result_base_pot_with_go_format
import zero.friends.gostopcalculator.shared.generated.resources.result_base_pot_with_go_mult_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_bonus_per_player_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_gobak_cover_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_gobak_exempt_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_own_base_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_own_base_mult_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_round_win
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_round_win_gobak_format
import zero.friends.gostopcalculator.shared.generated.resources.result_breakdown_sell_pay_format
import zero.friends.gostopcalculator.shared.generated.resources.result_seller_badge_cards_format
import zero.friends.gostopcalculator.shared.generated.resources.result_seller_formula_cards_format
import zero.friends.gostopcalculator.shared.generated.resources.result_seller_receive_each_format
import zero.friends.gostopcalculator.shared.generated.resources.result_three_fuck_banner
import zero.friends.gostopcalculator.shared.generated.resources.rule_bomb
import zero.friends.gostopcalculator.shared.generated.resources.rule_first_ddadak
import zero.friends.gostopcalculator.shared.generated.resources.rule_first_fuck
import zero.friends.gostopcalculator.shared.generated.resources.rule_fuck
import zero.friends.gostopcalculator.shared.generated.resources.rule_go_bak
import zero.friends.gostopcalculator.shared.generated.resources.rule_light_bak
import zero.friends.gostopcalculator.shared.generated.resources.rule_loser
import zero.friends.gostopcalculator.shared.generated.resources.rule_mong_bak
import zero.friends.gostopcalculator.shared.generated.resources.rule_pea_bak
import zero.friends.gostopcalculator.shared.generated.resources.rule_second_fuck
import zero.friends.gostopcalculator.shared.generated.resources.rule_sell
import zero.friends.gostopcalculator.shared.generated.resources.rule_seller_role
import zero.friends.gostopcalculator.shared.generated.resources.rule_shake
import zero.friends.gostopcalculator.shared.generated.resources.rule_three_fuck
import zero.friends.gostopcalculator.shared.generated.resources.rule_winner
import zero.friends.gostopcalculator.shared.generated.resources.trace_base_score
import zero.friends.gostopcalculator.shared.generated.resources.trace_go_bak_cover_format
import zero.friends.gostopcalculator.shared.generated.resources.trace_go_bak_exempt_formula_format
import zero.friends.gostopcalculator.shared.generated.resources.trace_go_bak_exempt_tag
import zero.friends.gostopcalculator.shared.generated.resources.trace_self_base_loss_format
import zero.friends.gostopcalculator.shared.generated.resources.won

@Composable
internal fun rememberTraceTexts(): RoundTraceFormatter.TraceTexts {
    val baseScoreTitle = stringResource(Res.string.trace_base_score)
    val baseLabel = stringResource(Res.string.base_label)
    val pointUnit = stringResource(Res.string.point)
    val goUnit = stringResource(Res.string.go)
    val bakUnit = stringResource(Res.string.bak_unit)
    val wonUnit = stringResource(Res.string.won)
    val personUnit = stringResource(Res.string.person_unit)
    val fuckName = stringResource(Res.string.rule_fuck)
    val firstDdadakName = stringResource(Res.string.rule_first_ddadak)
    val sellName = stringResource(Res.string.rule_sell)
    val winnerLabel = stringResource(Res.string.rule_winner)
    val loserLabel = stringResource(Res.string.rule_loser)
    val sellerRoleLabel = stringResource(Res.string.rule_seller_role)
    val threeFuckLabel = stringResource(Res.string.rule_three_fuck)
    val peaBakLabel = stringResource(Res.string.rule_pea_bak)
    val lightBakLabel = stringResource(Res.string.rule_light_bak)
    val mongBakLabel = stringResource(Res.string.rule_mong_bak)
    val goBakLabel = stringResource(Res.string.rule_go_bak)
    val goBakExemptLabel = stringResource(Res.string.trace_go_bak_exempt_tag)
    val selfBaseLossFormat = stringResource(Res.string.trace_self_base_loss_format)
    val goBakCoverFormat = stringResource(Res.string.trace_go_bak_cover_format)
    val goBakExemptFormulaFormat = stringResource(Res.string.trace_go_bak_exempt_formula_format)
    val firstFuckName = stringResource(Res.string.rule_first_fuck)
    val secondFuckName = stringResource(Res.string.rule_second_fuck)
    val threeFuckBanner = stringResource(Res.string.result_three_fuck_banner)
    val basePotNoGoFormat = stringResource(Res.string.result_base_pot_no_go_format)
    val basePotWithGoFormat = stringResource(Res.string.result_base_pot_with_go_format)
    val basePotWithGoMultFormat = stringResource(Res.string.result_base_pot_with_go_mult_format)
    val breakdownRoundWin = stringResource(Res.string.result_breakdown_round_win)
    val breakdownRoundWinGoBakFormat = stringResource(Res.string.result_breakdown_round_win_gobak_format)
    val breakdownOwnBaseFormat = stringResource(Res.string.result_breakdown_own_base_format)
    val breakdownOwnBaseMultFormat = stringResource(Res.string.result_breakdown_own_base_mult_format)
    val breakdownGoBakCoverFormat = stringResource(Res.string.result_breakdown_gobak_cover_format)
    val breakdownGoBakExemptFormat = stringResource(Res.string.result_breakdown_gobak_exempt_format)
    val breakdownBonusPerPlayerFormat = stringResource(Res.string.result_breakdown_bonus_per_player_format)
    val breakdownSellPayFormat = stringResource(Res.string.result_breakdown_sell_pay_format)
    val sellerBadgeCardsFormat = stringResource(Res.string.result_seller_badge_cards_format)
    val sellerFormulaCardsFormat = stringResource(Res.string.result_seller_formula_cards_format)
    val sellerReceiveEachFormat = stringResource(Res.string.result_seller_receive_each_format)
    val shakeName = stringResource(Res.string.rule_shake)
    val bombName = stringResource(Res.string.rule_bomb)
    val nagariName = stringResource(Res.string.nagari_label)
    val nagariStreakLabelFormat = stringResource(Res.string.nagari_streak_label_format)
    val basePotSpecialMultFormat = stringResource(Res.string.result_base_pot_special_mult_format)

    return remember(
        baseScoreTitle, baseLabel, pointUnit, goUnit, bakUnit, wonUnit, personUnit,
        fuckName, firstDdadakName, sellName, winnerLabel, loserLabel, sellerRoleLabel,
        threeFuckLabel, peaBakLabel, lightBakLabel, mongBakLabel, goBakLabel,
        goBakExemptLabel, selfBaseLossFormat, goBakCoverFormat, goBakExemptFormulaFormat,
        firstFuckName, secondFuckName, threeFuckBanner, basePotNoGoFormat, basePotWithGoFormat,
        basePotWithGoMultFormat, breakdownRoundWin, breakdownRoundWinGoBakFormat,
        breakdownOwnBaseFormat, breakdownOwnBaseMultFormat, breakdownGoBakCoverFormat,
        breakdownGoBakExemptFormat, breakdownBonusPerPlayerFormat, breakdownSellPayFormat,
        sellerBadgeCardsFormat, sellerFormulaCardsFormat, sellerReceiveEachFormat,
        shakeName, bombName, nagariName, nagariStreakLabelFormat, basePotSpecialMultFormat
    ) {
        RoundTraceFormatter.TraceTexts(
            baseScoreTitle = baseScoreTitle,
            baseLabel = baseLabel,
            pointUnit = pointUnit,
            goUnit = goUnit,
            bakUnit = bakUnit,
            wonUnit = wonUnit,
            personUnit = personUnit,
            fuckName = fuckName,
            firstDdadakName = firstDdadakName,
            sellName = sellName,
            winnerLabel = winnerLabel,
            loserLabel = loserLabel,
            sellerRoleLabel = sellerRoleLabel,
            threeFuckLabel = threeFuckLabel,
            peaBakLabel = peaBakLabel,
            lightBakLabel = lightBakLabel,
            mongBakLabel = mongBakLabel,
            goBakLabel = goBakLabel,
            goBakExemptLabel = goBakExemptLabel,
            selfBaseLossFormat = selfBaseLossFormat,
            goBakCoverFormat = goBakCoverFormat,
            goBakExemptFormulaFormat = goBakExemptFormulaFormat,
            firstFuckName = firstFuckName,
            secondFuckName = secondFuckName,
            threeFuckBanner = threeFuckBanner,
            basePotNoGoFormat = basePotNoGoFormat,
            basePotWithGoFormat = basePotWithGoFormat,
            basePotWithGoMultFormat = basePotWithGoMultFormat,
            breakdownRoundWin = breakdownRoundWin,
            breakdownRoundWinGoBakFormat = breakdownRoundWinGoBakFormat,
            breakdownOwnBaseFormat = breakdownOwnBaseFormat,
            breakdownOwnBaseMultFormat = breakdownOwnBaseMultFormat,
            breakdownGoBakCoverFormat = breakdownGoBakCoverFormat,
            breakdownGoBakExemptFormat = breakdownGoBakExemptFormat,
            breakdownBonusPerPlayerFormat = breakdownBonusPerPlayerFormat,
            breakdownSellPayFormat = breakdownSellPayFormat,
            sellerBadgeCardsFormat = sellerBadgeCardsFormat,
            sellerFormulaCardsFormat = sellerFormulaCardsFormat,
            sellerReceiveEachFormat = sellerReceiveEachFormat,
            shakeName = shakeName,
            bombName = bombName,
            nagariName = nagariName,
            nagariStreakLabelFormat = nagariStreakLabelFormat,
            basePotSpecialMultFormat = basePotSpecialMultFormat,
        )
    }
}
