package zero.friends.gostopcalculator.ui.board.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import zero.friends.domain.model.LoserOption
import zero.friends.domain.model.ScoreOption
import zero.friends.domain.model.TraceTag
import zero.friends.domain.usecase.calculate.isGoBakSoloCoverageMode
import zero.friends.gostopcalculator.navigation.LocalNativeTopBarHeight
import zero.friends.gostopcalculator.navigation.LocalUseNativeNavigation
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.calculate_history_text
import zero.friends.gostopcalculator.shared.generated.resources.ic_hero_calculate
import zero.friends.gostopcalculator.shared.generated.resources.result_badge_transfer_guide
import zero.friends.gostopcalculator.shared.generated.resources.result_detail_badge_breakdown_transfer
import zero.friends.gostopcalculator.shared.generated.resources.result_detail_section_players
import zero.friends.gostopcalculator.shared.generated.resources.result_section_players
import zero.friends.gostopcalculator.shared.generated.resources.result_settlement_subtitle
import zero.friends.gostopcalculator.shared.generated.resources.share
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement
import zero.friends.gostopcalculator.ui.ads.GoStopNativeAdCard
import zero.friends.gostopcalculator.ui.ads.GoStopNativeAdSlotState
import zero.friends.gostopcalculator.ui.ads.rememberGoStopNativeAdSlotState
import zero.friends.gostopcalculator.ui.board.score.common.ScoreBorderNeutral
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCanvasBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.board.score.common.StatusPillBadge
import zero.friends.gostopcalculator.ui.common.BackHandler
import zero.friends.gostopcalculator.ui.common.CenterTextTopBar

fun Modifier.drawGraphicsLayer(graphicsLayer: GraphicsLayer): Modifier =
    this.drawWithContent {
        graphicsLayer.record {
            this@drawWithContent.drawContent()
        }
        drawLayer(graphicsLayer)
    }

@Composable
fun ResultScreen(
    uiState: ResultUiState,
    roundTraceFormatter: RoundTraceFormatter? = null,
    onBackClick: () -> Unit = {},
    onShareClick: (GraphicsLayer) -> Unit = {},
    onShareCapture: (suspend (GraphicsLayer) -> Unit)? = null,
) {
    val stableOnBack = remember(onBackClick) { onBackClick }
    BackHandler(enabled = true) {
        stableOnBack()
    }

    val graphicsLayer = rememberGraphicsLayer()
    val adSlotState = rememberGoStopNativeAdSlotState(GoStopAdPlacement.RESULT_TOP_IN_FEED)
    var isCapturingForShare by remember { mutableStateOf(false) }
    val captureScope = rememberCoroutineScope()
    val stableOnShare: () -> Unit = {
        if (!isCapturingForShare) {
            val wasAdLoaded = adSlotState.isLoaded
            isCapturingForShare = true
            captureScope.launch {
                try {
                    if (wasAdLoaded) {
                        withFrameNanos { }
                        withFrameNanos { }
                    }
                    if (onShareCapture != null) {
                        onShareCapture(graphicsLayer)
                    } else {
                        onShareClick(graphicsLayer)
                    }
                } finally {
                    isCapturingForShare = false
                }
            }
        }
    }
    val showTopAd = adSlotState.isLoaded && !isCapturingForShare
    val useNativeNavigation = LocalUseNativeNavigation.current
    val topBarPadding = if (useNativeNavigation) LocalNativeTopBarHeight.current else 0.dp

    Scaffold(
        backgroundColor = ScoreCanvasBg,
        topBar = {
            CenterTextTopBar(
                text = uiState.gameName,
                isRed = false,
                isRedBackground = false,
                onBack = stableOnBack,
                onAction = stableOnShare,
                actionText = stringResource(Res.string.share)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            if (topBarPadding > 0.dp) {
                Spacer(modifier = Modifier.height(topBarPadding))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawGraphicsLayer(graphicsLayer)
                    .background(ScoreCanvasBg)
            ) {
                ResultContent(
                    uiState = uiState,
                    roundTraceFormatter = roundTraceFormatter,
                    adSlotState = adSlotState,
                    showTopAd = showTopAd,
                )
            }
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun ResultContent(
    uiState: ResultUiState,
    roundTraceFormatter: RoundTraceFormatter?,
    adSlotState: GoStopNativeAdSlotState,
    showTopAd: Boolean,
) {
    val isCalculateMode = when (uiState.screenType) {
        ScreenType.CALCULATE, ScreenType.Calculate -> true
        else -> false
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isCalculateMode) {
            ResultHeroCard(
                icon = Res.drawable.ic_hero_calculate,
                title = stringResource(Res.string.calculate_history_text),
                subtitle = stringResource(Res.string.result_settlement_subtitle),
                playerCount = uiState.gamers.size,
            )

            if (showTopAd) {
                GoStopNativeAdCard(state = adSlotState)
            }

            if (uiState.gamers.isNotEmpty()) {
                ResultSectionHeader(
                    title = stringResource(Res.string.result_section_players),
                    badgeText = stringResource(Res.string.result_badge_transfer_guide),
                )
            }

            uiState.gamers.forEachIndexed { index, gamer ->
                val stableKey = when {
                    gamer.playerId != 0L -> "player:${gamer.playerId}"
                    gamer.id != 0L -> "gamer:${gamer.id}"
                    else -> "idx:$index:${gamer.name}"
                }
                key(stableKey) {
                    GamerResultCard(
                        index = index,
                        gamer = gamer,
                    )
                }
            }
        } else {
            val trace = uiState.roundTrace
            val traceTexts = rememberTraceTexts()
            val fallbackFormatter = remember { RoundTraceFormatter() }
            val formatter = roundTraceFormatter ?: fallbackFormatter
            val potSummary = remember(trace, traceTexts, formatter) {
                trace?.let { formatter.toRoundBasePotSummary(it, traceTexts) }
            }
            val traceTermByGamerId = remember(trace) {
                trace?.terms?.associateBy { it.gamerId }.orEmpty()
            }
            val winnerId = remember(trace, uiState.gamers) {
                trace?.winnerId
                    ?: uiState.gamers.firstOrNull { it.winnerOption != null }?.id
                    ?: uiState.gamers.firstOrNull { ScoreOption.ThreeFuck in it.scoreOption }?.id
            }
            val loserCount = remember(uiState.gamers, winnerId, traceTermByGamerId) {
                uiState.gamers.count { gamer ->
                    val isSeller = traceTermByGamerId[gamer.id]?.factors?.isSeller == true ||
                        gamer.sellerOption != null
                    gamer.id != winnerId && !isSeller
                }
            }
            val hasGoBakPayer = remember(uiState.gamers, winnerId, traceTermByGamerId) {
                uiState.gamers.any { gamer ->
                    val isSeller = traceTermByGamerId[gamer.id]?.factors?.isSeller == true ||
                        gamer.sellerOption != null
                    gamer.id != winnerId && !isSeller && LoserOption.GoBak in gamer.loserOption
                }
            }

            DetailHeroCard(
                roundNumber = uiState.roundNumber,
                roundName = uiState.roundName,
                isNagari = uiState.isNagari,
                nagariStreak = uiState.nagariStreak,
                playerCount = uiState.gamers.size,
                potSummary = potSummary,
            )

            if (showTopAd) {
                GoStopNativeAdCard(state = adSlotState)
            }

            if (uiState.gamers.isNotEmpty()) {
                ResultSectionHeader(
                    title = stringResource(Res.string.result_detail_section_players),
                    badgeText = if (trace != null) {
                        stringResource(Res.string.result_detail_badge_breakdown_transfer)
                    } else {
                        stringResource(Res.string.result_badge_transfer_guide)
                    },
                )
            }

            uiState.gamers.forEachIndexed { index, gamer ->
                val detailKey = if (gamer.id != 0L) "gamer:${gamer.id}" else "idx:$index:${gamer.name}"
                key(detailKey) {
                    val term = traceTermByGamerId[gamer.id]
                    val isWinner = (trace != null && gamer.id == trace.winnerId) ||
                        (term != null && TraceTag.WINNER in term.traceTags) ||
                        (trace == null && gamer.id == winnerId)
                    val isSeller = !isWinner &&
                        ((term?.factors?.isSeller == true) || gamer.sellerOption != null)
                    val isSoloGoBakCoverage = term?.factors?.let {
                        it.isSoloGoBakMode || it.goBakCoveredAmount != 0 || it.coveredLosers.isNotEmpty()
                    } ?: isGoBakSoloCoverageMode(loserCount)
                    val includeLegacyDoubleGoBak = term?.factors?.let {
                        !it.isSoloGoBakMode && it.goBakCoveredAmount == 0 && it.coveredLosers.isEmpty()
                    } ?: !isGoBakSoloCoverageMode(loserCount)
                    val isGoBakExempt = when {
                        term != null -> {
                            TraceTag.GO_BAK_EXEMPT in term.traceTags || term.factors.goBakExemptedAmount != 0
                        }
                        else -> !isWinner && !isSeller && isSoloGoBakCoverage && hasGoBakPayer &&
                            LoserOption.GoBak !in gamer.loserOption
                    }

                    val sellerSummary = remember(isSeller, term, gamer, traceTexts, formatter) {
                        if (isSeller) formatter.toDetailSellerSummary(term, gamer, traceTexts) else null
                    }
                    val breakdownRows = remember(term, gamer, trace, traceTexts, formatter, uiState.gamers) {
                        term?.let {
                            formatter.toDetailCardBreakdown(it, gamer, trace, traceTexts, uiState.gamers)
                        }.orEmpty()
                    }

                    DetailGamerCard(
                        index = index,
                        gamer = gamer,
                        isWinner = isWinner,
                        isSeller = isSeller,
                        isGoBakExempt = isGoBakExempt,
                        isSoloGoBakCoverage = isSoloGoBakCoverage,
                        includeLegacyDoubleGoBak = includeLegacyDoubleGoBak,
                        sellerSummary = sellerSummary,
                        breakdownRows = breakdownRows,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultSectionHeader(
    title: String,
    badgeText: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = ScoreTextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        StatusPillBadge(
            text = badgeText,
            backgroundColor = Color.White,
            textColor = ScoreMutedText,
            borderColor = ScoreBorderNeutral,
            fontSize = 11.sp,
            horizontalPadding = 10.dp,
            verticalPadding = 4.dp
        )
    }
}
