package zero.friends.gostopcalculator.ui.board.score.manual

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.close
import zero.friends.gostopcalculator.shared.generated.resources.confirm
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_credit
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_credit_tap_hint
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_author_label
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_author_value
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_dialog_title
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_mod_label
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_mod_value
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_source_label
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_source_url
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_type_label
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_type_value
import zero.friends.gostopcalculator.shared.generated.resources.hwatu_license_url
import zero.friends.gostopcalculator.shared.generated.resources.ic_topbar_close
import zero.friends.gostopcalculator.shared.generated.resources.manual_filter_all
import zero.friends.gostopcalculator.shared.generated.resources.manual_filter_selling
import zero.friends.gostopcalculator.shared.generated.resources.manual_month_card_count
import zero.friends.gostopcalculator.shared.generated.resources.manual_selling_banner
import zero.friends.gostopcalculator.shared.generated.resources.selling_badge_gwang
import zero.friends.gostopcalculator.shared.generated.resources.selling_badge_ssangpi
import zero.friends.gostopcalculator.shared.generated.resources.selling_disclaimer
import zero.friends.gostopcalculator.shared.generated.resources.selling_section_gwang
import zero.friends.gostopcalculator.shared.generated.resources.selling_section_ssangpi
import zero.friends.gostopcalculator.ui.board.score.common.ScoreBorderNeutral
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDarkBadge
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMintBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMintText
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScoreNeutralBtnBg
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSubtleGray
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSummaryCardBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge
import zero.friends.gostopcalculator.ui.common.GoStopButton
import zero.friends.gostopcalculator.ui.common.enableTestTagsAsResourceId

private val GreenBg = Color(0xFFDCFCE7)
private val GreenText = Color(0xFF15803D)

@Composable
internal fun MonthlyCardsTab(
    hasBottomDock: Boolean = false,
    showSellingOnly: Boolean,
    onToggleFilter: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterToggleButton(
                text = stringResource(Res.string.manual_filter_all),
                selected = !showSellingOnly,
                selectedColor = ScoreDarkBadge,
                testTagName = "manual_filter_all",
                onClick = { onToggleFilter(false) },
                modifier = Modifier.weight(1f),
            )
            FilterToggleButton(
                text = stringResource(Res.string.manual_filter_selling),
                selected = showSellingOnly,
                selectedColor = ScorePrimaryRed,
                testTagName = "manual_filter_selling",
                onClick = { onToggleFilter(true) },
                modifier = Modifier.weight(1f),
            )
        }
        ManualPageList(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            topPadding = 6.dp,
            hasBottomDock = hasBottomDock,
        ) {
            if (showSellingOnly) {
                item(key = "selling_banner", contentType = "banner") {
                    ManualInfoBanner(stringResource(Res.string.manual_selling_banner))
                }
                item(key = "selling_gwang_card", contentType = "manual_card") {
                    ManualCard {
                        SellingGroupHeader(
                            title = stringResource(Res.string.selling_section_gwang),
                            badgeText = stringResource(Res.string.selling_badge_gwang),
                            badgeBg = ScoreSoftPinkBg,
                            badgeTextColor = ScorePrimaryRed,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            HwatuDeck.sellingGwangEntries.forEach { entry ->
                                SellingCardTile(entry = entry, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                item(key = "selling_ssangpi_card", contentType = "manual_card") {
                    ManualCard {
                        SellingGroupHeader(
                            title = stringResource(Res.string.selling_section_ssangpi),
                            badgeText = stringResource(Res.string.selling_badge_ssangpi),
                            badgeBg = ScoreMintBg,
                            badgeTextColor = ScoreMintText,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HwatuDeck.sellingSsangpiEntries.forEach { entry ->
                                SellingCardTile(entry = entry, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                item(key = "selling_disclaimer", contentType = "disclaimer") {
                    Text(
                        text = stringResource(Res.string.selling_disclaimer),
                        fontSize = 11.5.sp,
                        color = ScoreSubtleGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                items(
                    items = HwatuDeck.monthlySections,
                    key = { it.month },
                    contentType = { "monthly_section" },
                ) { section ->
                    ManualCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(section.nameRes),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoreTextDark,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.manual_month_card_count),
                                fontSize = 11.5.sp,
                                color = ScoreSubtleGray,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            section.cards.forEach { card ->
                                MonthlyCardTile(card = card, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item(key = "hwatu_credit", contentType = "credit_footer") {
                HwatuCreditFooter()
            }
        }
    }
}

@Composable
private fun FilterToggleButton(
    text: String,
    selected: Boolean,
    selectedColor: Color,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .testTag(testTagName)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) selectedColor else Color.White,
        border = if (selected) null else BorderStroke(1.dp, ScoreBorderNeutral),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else ScoreMutedText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MonthlyCardTile(
    card: HwatuCardEntry,
    modifier: Modifier = Modifier,
) {
    val roleLabel = stringResource(card.role.labelRes)
    val (badgeBg, badgeText) = roleColors(card.role)
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(card.drawable),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(103f / 168f)
                .clip(RoundedCornerShape(5.dp))
                .border(0.5.dp, ScoreBorderNeutral, RoundedCornerShape(5.dp))
        )
        Spacer(modifier = Modifier.height(5.dp))
        StatusPillBadge(
            text = roleLabel,
            backgroundColor = badgeBg,
            textColor = badgeText,
            fontSize = 9.5.sp,
            horizontalPadding = 6.dp,
            verticalPadding = 2.dp,
            maxLines = 2,
        )
    }
}

@Composable
private fun SellingGroupHeader(
    title: String,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = ScoreTextDark,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        StatusPillBadge(
            text = badgeText,
            backgroundColor = badgeBg,
            textColor = badgeTextColor,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun SellingCardTile(
    entry: SellingCardEntry,
    modifier: Modifier = Modifier,
) {
    val month = stringResource(entry.monthRes)
    val name = stringResource(entry.nameRes)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(entry.drawable),
            contentDescription = "$month $name",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(103f / 168f)
                .clip(RoundedCornerShape(5.dp))
                .border(0.5.dp, ScoreBorderNeutral, RoundedCornerShape(5.dp))
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = month,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ScoreTextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = name,
            fontSize = 10.sp,
            color = if (entry.isBiGwang) ScorePrimaryRed else ScoreMutedText,
            fontWeight = if (entry.isBiGwang) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun HwatuCreditFooter() {
    var showLicenseDialog by rememberSaveable { mutableStateOf(false) }

    if (showLicenseDialog) {
        HwatuLicenseDialog(onDismiss = { showLicenseDialog = false })
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(8.dp))
            .testTag("hwatu_credit_footer")
            .clickable(role = Role.Button, onClick = { showLicenseDialog = true })
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.hwatu_credit),
            fontSize = 10.5.sp,
            color = ScoreSubtleGray,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(Res.string.hwatu_credit_tap_hint),
            fontSize = 10.5.sp,
            color = ScorePrimaryRed,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HwatuLicenseDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val sourceUrl = stringResource(Res.string.hwatu_license_source_url)
    val licenseUrl = stringResource(Res.string.hwatu_license_url)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 390.dp)
                .heightIn(max = 640.dp)
                .enableTestTagsAsResourceId()
                .testTag("hwatu_license_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            elevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.hwatu_license_dialog_title),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoreTextDark,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ScoreNeutralBtnBg)
                            .clickable(role = Role.Button, onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_topbar_close),
                            contentDescription = stringResource(Res.string.close),
                            tint = ScoreMutedText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                LicenseInfoBlock(
                    label = stringResource(Res.string.hwatu_license_author_label),
                    value = stringResource(Res.string.hwatu_license_author_value),
                )
                Spacer(modifier = Modifier.height(10.dp))
                LicenseInfoBlock(
                    label = stringResource(Res.string.hwatu_license_source_label),
                    value = sourceUrl,
                    isLink = true,
                    onClick = { runCatching { uriHandler.openUri(sourceUrl) } },
                )
                Spacer(modifier = Modifier.height(10.dp))
                LicenseInfoBlock(
                    label = stringResource(Res.string.hwatu_license_type_label),
                    value = stringResource(Res.string.hwatu_license_type_value),
                    secondaryLink = licenseUrl,
                    onClick = { runCatching { uriHandler.openUri(licenseUrl) } },
                )
                Spacer(modifier = Modifier.height(10.dp))
                LicenseInfoBlock(
                    label = stringResource(Res.string.hwatu_license_mod_label),
                    value = stringResource(Res.string.hwatu_license_mod_value),
                )
                Spacer(modifier = Modifier.height(18.dp))
                GoStopButton(
                    text = stringResource(Res.string.confirm),
                    onClick = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun LicenseInfoBlock(
    label: String,
    value: String,
    isLink: Boolean = false,
    secondaryLink: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(12.dp),
        color = ScoreSummaryCardBg,
        border = BorderStroke(1.dp, ScoreCardBorder),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ScoreSubtleGray,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = if (isLink) ScorePrimaryRed else ScoreTextDark,
                fontWeight = if (isLink) FontWeight.SemiBold else FontWeight.Medium,
                textDecoration = if (isLink) TextDecoration.Underline else TextDecoration.None,
            )
            if (secondaryLink != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = secondaryLink,
                    fontSize = 12.sp,
                    color = ScorePrimaryRed,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                )
            }
        }
    }
}

private fun roleColors(role: HwatuCardRole): Pair<Color, Color> = when (role) {
    HwatuCardRole.GWANG, HwatuCardRole.BI_GWANG, HwatuCardRole.HONGDAN -> ScoreSoftPinkBg to ScorePrimaryRed
    HwatuCardRole.GODORI -> AmberBg to AmberText
    HwatuCardRole.YEOL, HwatuCardRole.TTI -> AmberBg to AmberText
    HwatuCardRole.YEOL_SSANGPI, HwatuCardRole.SSANGPI -> ScoreMintBg to ScoreMintText
    HwatuCardRole.CHEONGDAN -> BlueBg to BlueText
    HwatuCardRole.CHODAN -> GreenBg to GreenText
    HwatuCardRole.PI -> ScoreNeutralBtnBg to ScoreMutedText
}
