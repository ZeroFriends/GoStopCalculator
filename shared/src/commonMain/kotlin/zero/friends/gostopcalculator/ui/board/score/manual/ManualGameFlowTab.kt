package zero.friends.gostopcalculator.ui.board.score.manual

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_2p_floor
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_2p_hand
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_2p_target
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_2p_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_3p_floor
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_3p_hand
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_3p_target
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_3p_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_4p_note
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_4p_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_deck_tip
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_label_floor
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_label_hand
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_label_target
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_selling_shortcut
import zero.friends.gostopcalculator.shared.generated.resources.manual_setup_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_1_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_1_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_2_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_2_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_3_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_3_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_4_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_step_4_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_steps_title
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_ddadak
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_ddadak_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_jjok
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_jjok_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_ppeok
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_ppeok_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_ppeok_tag
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_sseul
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_sseul_desc
import zero.friends.gostopcalculator.shared.generated.resources.manual_term_steal_tag
import zero.friends.gostopcalculator.shared.generated.resources.manual_terms_badge
import zero.friends.gostopcalculator.shared.generated.resources.manual_terms_tip
import zero.friends.gostopcalculator.shared.generated.resources.manual_terms_title
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScoreNeutralBtnBg
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSubtleGray
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSummaryCardBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge

@Composable
internal fun GameFlowTab(
    hasBottomDock: Boolean = false,
    onOpenSellingCards: () -> Unit,
) {
    ManualPageList(hasBottomDock = hasBottomDock) {
        item(key = "setup_card", contentType = "manual_card") {
            ManualCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.manual_setup_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoreTextDark,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPillBadge(
                        text = stringResource(Res.string.manual_setup_badge),
                        backgroundColor = ScoreNeutralBtnBg,
                        textColor = ScoreMutedText,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SetupColumn(
                        title = stringResource(Res.string.manual_setup_2p_title),
                        target = stringResource(Res.string.manual_setup_2p_target),
                        floor = stringResource(Res.string.manual_setup_2p_floor),
                        hand = stringResource(Res.string.manual_setup_2p_hand),
                        isHighlighted = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    SetupColumn(
                        title = stringResource(Res.string.manual_setup_3p_title),
                        target = stringResource(Res.string.manual_setup_3p_target),
                        floor = stringResource(Res.string.manual_setup_3p_floor),
                        hand = stringResource(Res.string.manual_setup_3p_hand),
                        isHighlighted = true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    SetupColumn(
                        title = stringResource(Res.string.manual_setup_4p_title),
                        target = stringResource(Res.string.manual_setup_3p_target),
                        floor = stringResource(Res.string.manual_setup_3p_floor),
                        hand = stringResource(Res.string.manual_setup_3p_hand),
                        footnote = stringResource(Res.string.manual_setup_4p_note),
                        isHighlighted = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = ScoreSummaryCardBg,
                ) {
                    Text(
                        text = stringResource(Res.string.manual_setup_deck_tip),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = ScoreMutedText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("manual_selling_shortcut")
                        .clickable(role = Role.Button, onClick = onOpenSellingCards),
                    shape = RoundedCornerShape(10.dp),
                    color = ScoreSoftPinkBg,
                    border = BorderStroke(1.dp, ScoreSoftPinkBorder),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.manual_setup_selling_shortcut),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScorePrimaryRed,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        item(key = "steps_card", contentType = "manual_card") {
            ManualCard {
                Text(
                    text = stringResource(Res.string.manual_steps_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScoreTextDark,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowStepRow(1, stringResource(Res.string.manual_step_1_title), stringResource(Res.string.manual_step_1_desc))
                    FlowStepRow(2, stringResource(Res.string.manual_step_2_title), stringResource(Res.string.manual_step_2_desc))
                    FlowStepRow(3, stringResource(Res.string.manual_step_3_title), stringResource(Res.string.manual_step_3_desc))
                    FlowStepRow(4, stringResource(Res.string.manual_step_4_title), stringResource(Res.string.manual_step_4_desc), emphasized = true)
                }
            }
        }

        item(key = "terms_card", contentType = "manual_card") {
            ManualCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.manual_terms_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoreTextDark,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPillBadge(
                        text = stringResource(Res.string.manual_terms_badge),
                        backgroundColor = ScoreNeutralBtnBg,
                        textColor = ScoreMutedText,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TermTile(
                        title = stringResource(Res.string.manual_term_jjok),
                        tag = stringResource(Res.string.manual_term_steal_tag),
                        desc = stringResource(Res.string.manual_term_jjok_desc),
                        isPenalty = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    TermTile(
                        title = stringResource(Res.string.manual_term_ddadak),
                        tag = stringResource(Res.string.manual_term_steal_tag),
                        desc = stringResource(Res.string.manual_term_ddadak_desc),
                        isPenalty = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TermTile(
                        title = stringResource(Res.string.manual_term_sseul),
                        tag = stringResource(Res.string.manual_term_steal_tag),
                        desc = stringResource(Res.string.manual_term_sseul_desc),
                        isPenalty = false,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    TermTile(
                        title = stringResource(Res.string.manual_term_ppeok),
                        tag = stringResource(Res.string.manual_term_ppeok_tag),
                        desc = stringResource(Res.string.manual_term_ppeok_desc),
                        isPenalty = true,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(Res.string.manual_terms_tip),
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = ScoreMutedText,
                )
            }
        }
    }
}

@Composable
private fun SetupColumn(
    title: String,
    target: String,
    floor: String,
    hand: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
    footnote: String? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isHighlighted) ScoreSoftPinkBg else ScoreSummaryCardBg,
        border = BorderStroke(1.dp, if (isHighlighted) ScorePrimaryRed else ScoreCardBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) ScorePrimaryRed else ScoreTextDark,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SetupStatItem(stringResource(Res.string.manual_setup_label_target), target, highlighted = true)
            Spacer(modifier = Modifier.height(6.dp))
            SetupStatItem(stringResource(Res.string.manual_setup_label_floor), floor)
            Spacer(modifier = Modifier.height(6.dp))
            SetupStatItem(stringResource(Res.string.manual_setup_label_hand), hand)
            if (footnote != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = footnote,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScorePrimaryRed,
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun SetupStatItem(label: String, value: String, highlighted: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = ScoreSubtleGray)
        Text(
            text = value,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) ScorePrimaryRed else ScoreTextDark,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FlowStepRow(
    step: Int,
    title: String,
    desc: String,
    emphasized: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (emphasized) ScoreSoftPinkBg else ScoreSummaryCardBg,
        border = if (emphasized) BorderStroke(1.dp, ScoreSoftPinkBorder) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(ScorePrimaryRed),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = step.toString(),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScoreTextDark,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = ScoreMutedText,
                )
            }
        }
    }
}

@Composable
private fun TermTile(
    title: String,
    tag: String,
    desc: String,
    isPenalty: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ScoreSummaryCardBg,
        border = BorderStroke(1.dp, ScoreCardBorder),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScoreTextDark,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(4.dp))
                StatusPillBadge(
                    text = tag,
                    backgroundColor = if (isPenalty) AmberBg else ScoreSoftPinkBg,
                    textColor = if (isPenalty) AmberText else ScorePrimaryRed,
                    fontSize = 10.sp,
                    horizontalPadding = 6.dp,
                    verticalPadding = 2.dp,
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = desc,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = ScoreMutedText,
            )
        }
    }
}
