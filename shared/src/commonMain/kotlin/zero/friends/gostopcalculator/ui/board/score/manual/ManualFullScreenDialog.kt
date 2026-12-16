package zero.friends.gostopcalculator.ui.board.score.manual

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import zero.friends.gostopcalculator.navigation.LocalNativeTopBarHeight
import zero.friends.gostopcalculator.navigation.LocalUseNativeNavigation
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.manual
import zero.friends.gostopcalculator.shared.generated.resources.manual_subtitle
import zero.friends.gostopcalculator.shared.generated.resources.manual_title
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement
import zero.friends.gostopcalculator.ui.ads.GoStopNativeAdBottomDock
import zero.friends.gostopcalculator.ui.ads.rememberGoStopNativeAdSlotState
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCanvasBg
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
import zero.friends.gostopcalculator.ui.common.BackHandler
import zero.friends.gostopcalculator.ui.common.CenterTextTopBar
import zero.friends.gostopcalculator.ui.common.GoStopDivider
import zero.friends.gostopcalculator.ui.dialog.FullScreenDialog
import zero.friends.gostopcalculator.util.analytics.GoStopScreenName
import zero.friends.gostopcalculator.util.analytics.TrackScreenView

internal val AmberBg = Color(0xFFFFFBEB)
internal val AmberText = Color(0xFFB45309)
internal val BlueBg = Color(0xFFDBEAFE)
internal val BlueText = Color(0xFF1D4ED8)

@Composable
fun ManualFullScreenDialog(
    initialTab: Int = 0,
    onDismiss: () -> Unit = {}
) {
    FullScreenDialog(onDismiss = onDismiss) {
        ManualScreen(
            initialTab = initialTab,
            onBack = onDismiss,
        )
    }
}

@Composable
fun ManualScreen(
    initialTab: Int = 0,
    onBack: () -> Unit = {}
) {
    TrackScreenView(
        screenName = GoStopScreenName.MANUAL,
        screenClass = "ManualScreen",
    )

    BackHandler(enabled = true) {
        onBack()
    }

    val safeInitialTab = ManualTab.fromIndex(initialTab).index
    val pagerState = rememberPagerState(
        initialPage = safeInitialTab,
        pageCount = { ManualTab.entries.size },
    )
    var showSellingOnly by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val topBarPadding = if (LocalUseNativeNavigation.current) LocalNativeTopBarHeight.current else 0.dp
    val adSlotState = rememberGoStopNativeAdSlotState(GoStopAdPlacement.MANUAL_BOTTOM_DOCK)
    val hasBottomDock = adSlotState.isLoaded

    Scaffold(
        scaffoldState = rememberScaffoldState(),
        topBar = {
            CenterTextTopBar(
                text = stringResource(Res.string.manual_title),
                onBack = onBack,
                isRed = false
            )
        },
        bottomBar = {
            if (hasBottomDock) {
                GoStopNativeAdBottomDock(state = adSlotState)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .padding(top = topBarPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.manual),
                    fontSize = 22.sp,
                    color = ScoreTextDark,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(Res.string.manual_subtitle),
                    fontSize = 12.5.sp,
                    color = ScoreMutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                ManualTabBar(
                    selectedIndex = pagerState.currentPage,
                    onSelectTab = { index ->
                        scope.launch { pagerState.animateScrollToPage(index) }
                    }
                )
            }
            GoStopDivider()
            HorizontalPager(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(color = ScoreCanvasBg),
                state = pagerState,
                beyondViewportPageCount = 1,
            ) { page ->
                when (ManualTab.fromIndex(page)) {
                    ManualTab.GameFlow -> GameFlowTab(
                        hasBottomDock = hasBottomDock,
                        onOpenSellingCards = {
                            showSellingOnly = true
                            scope.launch { pagerState.animateScrollToPage(ManualTab.MonthlyCards.index) }
                        }
                    )
                    ManualTab.CardScores -> CardScoresTab(hasBottomDock = hasBottomDock)
                    ManualTab.GoAndBonus -> GoAndBonusTab(hasBottomDock = hasBottomDock)
                    ManualTab.Penalties -> PenaltiesTab(hasBottomDock = hasBottomDock)
                    ManualTab.MonthlyCards -> MonthlyCardsTab(
                        hasBottomDock = hasBottomDock,
                        showSellingOnly = showSellingOnly,
                        onToggleFilter = { showSellingOnly = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualTabBar(
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem(selectedIndex)
    }
    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(
            items = ManualTab.entries,
            key = { it.index },
        ) { tab ->
            val selected = selectedIndex == tab.index
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .testTag("manual_tab_${tab.index}")
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onSelectTab(tab.index) },
                    ),
                shape = RoundedCornerShape(100.dp),
                color = if (selected) ScorePrimaryRed else ScoreNeutralBtnBg,
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(tab.labelRes),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (selected) Color.White else ScoreMutedText,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ManualPageList(
    modifier: Modifier = Modifier.fillMaxSize(),
    topPadding: Dp = 14.dp,
    hasBottomDock: Boolean = false,
    content: LazyListScope.() -> Unit,
) {
    val navBarBottom = if (hasBottomDock) 0.dp else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topPadding,
            bottom = 20.dp + navBarBottom,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
internal fun ManualCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ScoreCardBorder,
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(borderWidth, borderColor),
        elevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            content = content,
        )
    }
}

@Composable
internal fun ManualSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = ScoreMutedText,
        modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
    )
}

@Composable
internal fun ManualInfoBanner(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = ScoreSoftPinkBg,
        border = BorderStroke(1.dp, ScoreSoftPinkBorder),
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = ScoreTextDark,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
internal fun RuleDetailCard(
    title: String,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
    body: String,
    footerNote: String? = null,
) {
    ManualCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ScoreTextDark,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            StatusPillBadge(
                text = badgeText,
                backgroundColor = badgeBg,
                textColor = badgeTextColor,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = ScoreMutedText,
        )
        if (footerNote != null) {
            Spacer(modifier = Modifier.height(8.dp))
            GoStopDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = footerNote,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = ScoreSubtleGray,
            )
        }
    }
}

@Composable
internal fun CompactSubRow(
    label: String,
    desc: String,
    highlighted: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = if (highlighted) ScoreSoftPinkBg else ScoreSummaryCardBg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) ScorePrimaryRed else ScoreTextDark,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                color = if (highlighted) ScorePrimaryRed else ScoreMutedText,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
