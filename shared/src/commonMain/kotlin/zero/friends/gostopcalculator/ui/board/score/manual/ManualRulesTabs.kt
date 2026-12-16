package zero.friends.gostopcalculator.ui.board.score.manual

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.manual_bak_banner
import zero.friends.gostopcalculator.shared.generated.resources.manual_bak_sec_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_bak_x2_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_first_ddadak_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_first_ddadak_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_first_ddadak_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_counter_note
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_sec_special
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_sec_winner
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_stack_tip
import zero.friends.gostopcalculator.shared.generated.resources.manual_go_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_2p_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_2p_label
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_3p_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_3p_label
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_note
import zero.friends.gostopcalculator.shared.generated.resources.manual_gobak_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_gwangbak_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_gwangbak_note
import zero.friends.gostopcalculator.shared.generated.resources.manual_meongbak_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_meongbak_note
import zero.friends.gostopcalculator.shared.generated.resources.manual_meongdda_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_meongdda_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_meongdda_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_nagari_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_nagari_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_nagari_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_pibak_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_pibak_note
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_1_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_1_label
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_2_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_2_label
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_3_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_3_label
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_ppeok_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_score_sec_gwang
import zero.friends.gostopcalculator.shared.generated.resources.manual_score_sec_others
import zero.friends.gostopcalculator.shared.generated.resources.manual_shake_bomb_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_shake_bomb_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_shake_bomb_title
import zero.friends.gostopcalculator.shared.generated.resources.rule_light_bak
import zero.friends.gostopcalculator.shared.generated.resources.rule_mong_bak
import zero.friends.gostopcalculator.shared.generated.resources.rule_pea_bak
import zero.friends.gostopcalculator.ui.board.score.common.ScoreBorderNeutral
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDarkBadge
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScoreNeutralBtnBg
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSummaryCardBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge

@Composable
internal fun CardScoresTab(hasBottomDock: Boolean = false) {
    ManualPageList(hasBottomDock = hasBottomDock) {
        item(key = "sec_gwang", contentType = "section_title") {
            ManualSectionTitle(stringResource(Res.string.manual_score_sec_gwang))
        }
        itemsIndexed(
            items = HwatuDeck.gwangScoreComboPairs,
            key = { index, _ -> "gwang_row_$index" },
            contentType = { _, _ -> "score_combo_row" },
        ) { _, pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { combo ->
                    ScoreComboCard(
                        spec = combo,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
        item(key = "sec_others", contentType = "section_title") {
            Spacer(modifier = Modifier.height(2.dp))
            ManualSectionTitle(stringResource(Res.string.manual_score_sec_others))
        }
        itemsIndexed(
            items = HwatuDeck.otherScoreComboPairs,
            key = { index, _ -> "other_row_$index" },
            contentType = { _, _ -> "score_combo_row" },
        ) { _, pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { combo ->
                    ScoreComboCard(
                        spec = combo,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
        item(key = "pi_full", contentType = "score_combo_full") {
            ScoreComboCard(
                spec = HwatuDeck.piScoreCombo,
                modifier = Modifier.fillMaxWidth(),
                compactCards = false,
            )
        }
        item(key = "scores_credit", contentType = "credit_footer") {
            HwatuCreditFooter()
        }
    }
}

@Composable
private fun ScoreComboCard(
    spec: ScoreComboCardSpec,
    modifier: Modifier = Modifier,
    compactCards: Boolean = spec.cards.size >= 5,
) {
    ManualCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ScoreSummaryCardBg)
                .padding(vertical = 8.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            val cardWidth = if (compactCards) 28.dp else 34.dp
            val cardHeight = if (compactCards) 46.dp else 56.dp
            val effectiveOverlap = if (compactCards) maxOf(spec.overlapDp, 13) else spec.overlapDp
            val step = cardWidth - effectiveOverlap.dp
            Box(
                modifier = Modifier.size(
                    width = cardWidth + step * (spec.cards.size - 1),
                    height = cardHeight,
                ),
                contentAlignment = Alignment.CenterStart,
            ) {
                spec.cards.forEachIndexed { index, drawableRes ->
                    Image(
                        painter = painterResource(drawableRes),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .offset(x = step * index)
                            .size(width = cardWidth, height = cardHeight)
                            .clip(RoundedCornerShape(4.dp))
                            .border(0.5.dp, ScoreBorderNeutral, RoundedCornerShape(4.dp))
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(spec.titleRes),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = ScoreTextDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(4.dp))
            StatusPillBadge(
                text = stringResource(spec.badgeRes),
                backgroundColor = ScorePrimaryRed,
                textColor = Color.White,
                fontSize = 11.sp,
                horizontalPadding = 7.dp,
                verticalPadding = 2.dp,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(spec.descRes),
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = ScoreMutedText,
        )
    }
}

@Composable
internal fun GoAndBonusTab(hasBottomDock: Boolean = false) {
    ManualPageList(hasBottomDock = hasBottomDock) {
        item(key = "sec_winner_bonus", contentType = "section_title") {
            ManualSectionTitle(stringResource(Res.string.manual_go_sec_winner))
        }
        item(key = "go_card", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.manual_go_title),
                badgeText = stringResource(Res.string.manual_go_badge),
                badgeBg = ScoreSoftPinkBg,
                badgeTextColor = ScorePrimaryRed,
                body = stringResource(Res.string.manual_go_desc),
                footerNote = stringResource(Res.string.manual_go_counter_note),
            )
        }
        item(key = "shake_bomb_card", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.manual_shake_bomb_title),
                badgeText = stringResource(Res.string.manual_shake_bomb_badge),
                badgeBg = ScoreSoftPinkBg,
                badgeTextColor = ScorePrimaryRed,
                body = stringResource(Res.string.manual_shake_bomb_desc),
            )
        }
        item(key = "meongdda_card", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.manual_meongdda_title),
                badgeText = stringResource(Res.string.manual_meongdda_badge),
                badgeBg = AmberBg,
                badgeTextColor = AmberText,
                body = stringResource(Res.string.manual_meongdda_desc),
            )
        }
        item(key = "sec_special", contentType = "section_title") {
            Spacer(modifier = Modifier.height(2.dp))
            ManualSectionTitle(stringResource(Res.string.manual_go_sec_special))
        }
        item(key = "ppeok_card", contentType = "manual_card") {
            ManualCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.manual_ppeok_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoreTextDark,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPillBadge(
                        text = stringResource(Res.string.manual_ppeok_badge),
                        backgroundColor = ScoreNeutralBtnBg,
                        textColor = ScoreMutedText,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactSubRow(
                        label = stringResource(Res.string.manual_ppeok_1_label),
                        desc = stringResource(Res.string.manual_ppeok_1_desc),
                        highlighted = false,
                    )
                    CompactSubRow(
                        label = stringResource(Res.string.manual_ppeok_2_label),
                        desc = stringResource(Res.string.manual_ppeok_2_desc),
                        highlighted = false,
                    )
                    CompactSubRow(
                        label = stringResource(Res.string.manual_ppeok_3_label),
                        desc = stringResource(Res.string.manual_ppeok_3_desc),
                        highlighted = true,
                    )
                }
            }
        }
        item(key = "first_ddadak_card", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.manual_first_ddadak_title),
                badgeText = stringResource(Res.string.manual_first_ddadak_badge),
                badgeBg = BlueBg,
                badgeTextColor = BlueText,
                body = stringResource(Res.string.manual_first_ddadak_desc),
            )
        }
        item(key = "nagari_card", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.manual_nagari_title),
                badgeText = stringResource(Res.string.manual_nagari_badge),
                badgeBg = ScoreDarkBadge,
                badgeTextColor = Color.White,
                body = stringResource(Res.string.manual_nagari_desc),
            )
        }
        item(key = "stack_tip", contentType = "banner") {
            ManualInfoBanner(stringResource(Res.string.manual_go_stack_tip))
        }
    }
}

@Composable
internal fun PenaltiesTab(hasBottomDock: Boolean = false) {
    val x2Badge = stringResource(Res.string.manual_bak_x2_badge)
    ManualPageList(hasBottomDock = hasBottomDock) {
        item(key = "bak_banner", contentType = "banner") {
            ManualInfoBanner(stringResource(Res.string.manual_bak_banner))
        }
        item(key = "bak_sec", contentType = "section_title") {
            ManualSectionTitle(stringResource(Res.string.manual_bak_sec_title))
        }
        item(key = "pibak", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.rule_pea_bak),
                badgeText = x2Badge,
                badgeBg = ScoreSoftPinkBg,
                badgeTextColor = ScorePrimaryRed,
                body = stringResource(Res.string.manual_pibak_desc),
                footerNote = stringResource(Res.string.manual_pibak_note),
            )
        }
        item(key = "gwangbak", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.rule_light_bak),
                badgeText = x2Badge,
                badgeBg = ScoreSoftPinkBg,
                badgeTextColor = ScorePrimaryRed,
                body = stringResource(Res.string.manual_gwangbak_desc),
                footerNote = stringResource(Res.string.manual_gwangbak_note),
            )
        }
        item(key = "meongbak", contentType = "rule_detail_card") {
            RuleDetailCard(
                title = stringResource(Res.string.rule_mong_bak),
                badgeText = x2Badge,
                badgeBg = ScoreSoftPinkBg,
                badgeTextColor = ScorePrimaryRed,
                body = stringResource(Res.string.manual_meongbak_desc),
                footerNote = stringResource(Res.string.manual_meongbak_note),
            )
        }
        item(key = "gobak", contentType = "manual_card") {
            ManualCard(borderColor = ScorePrimaryRed, borderWidth = 1.5.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.manual_gobak_title),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoreTextDark,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPillBadge(
                        text = stringResource(Res.string.manual_gobak_badge),
                        backgroundColor = ScorePrimaryRed,
                        textColor = Color.White,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.manual_gobak_desc),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = ScoreMutedText,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactSubRow(
                        label = stringResource(Res.string.manual_gobak_2p_label),
                        desc = stringResource(Res.string.manual_gobak_2p_desc),
                        highlighted = true,
                    )
                    CompactSubRow(
                        label = stringResource(Res.string.manual_gobak_3p_label),
                        desc = stringResource(Res.string.manual_gobak_3p_desc),
                        highlighted = true,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.manual_gobak_note),
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = ScoreMutedText,
                )
            }
        }
    }
}
