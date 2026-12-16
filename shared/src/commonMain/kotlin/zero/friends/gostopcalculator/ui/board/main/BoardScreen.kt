package zero.friends.gostopcalculator.ui.board.main

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import zero.friends.domain.model.PlayerResult
import zero.friends.domain.usecase.calculate.calculateNagariMultiplier
import zero.friends.gostopcalculator.shared.generated.resources.Res
import zero.friends.gostopcalculator.shared.generated.resources.calculate_history
import zero.friends.gostopcalculator.shared.generated.resources.delete
import zero.friends.gostopcalculator.shared.generated.resources.delete_caution_badge
import zero.friends.gostopcalculator.shared.generated.resources.delete_dialog_title
import zero.friends.gostopcalculator.shared.generated.resources.delete_round_action
import zero.friends.gostopcalculator.shared.generated.resources.detail_text
import zero.friends.gostopcalculator.shared.generated.resources.empty_game_log
import zero.friends.gostopcalculator.shared.generated.resources.game_history
import zero.friends.gostopcalculator.shared.generated.resources.ic_error_outline_black
import zero.friends.gostopcalculator.shared.generated.resources.ic_menu_book
import zero.friends.gostopcalculator.shared.generated.resources.income_history
import zero.friends.gostopcalculator.shared.generated.resources.info_game_start
import zero.friends.gostopcalculator.shared.generated.resources.manage_round_label
import zero.friends.gostopcalculator.shared.generated.resources.manual_entry_board
import zero.friends.gostopcalculator.shared.generated.resources.nagari_board_strip_more_cd
import zero.friends.gostopcalculator.shared.generated.resources.nagari_board_strip_single
import zero.friends.gostopcalculator.shared.generated.resources.nagari_board_strip_streak_format
import zero.friends.gostopcalculator.shared.generated.resources.rename_confirm
import zero.friends.gostopcalculator.shared.generated.resources.rename_round_action
import zero.friends.gostopcalculator.shared.generated.resources.rename_round_helper_format
import zero.friends.gostopcalculator.shared.generated.resources.rename_round_placeholder
import zero.friends.gostopcalculator.shared.generated.resources.round_number_format
import zero.friends.gostopcalculator.shared.generated.resources.rule_title_text
import zero.friends.gostopcalculator.shared.generated.resources.start_game
import zero.friends.gostopcalculator.shared.generated.resources.won
import zero.friends.gostopcalculator.navigation.LocalNativeTopBarHeight
import zero.friends.gostopcalculator.navigation.LocalScreenVisible
import zero.friends.gostopcalculator.navigation.LocalUseNativeNavigation
import zero.friends.gostopcalculator.theme.Blue
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement
import zero.friends.gostopcalculator.ui.ads.GoStopNativeAdCard
import zero.friends.gostopcalculator.ui.ads.rememberGoStopNativeAdSlotState
import zero.friends.gostopcalculator.ui.board.score.common.PlayerIndexBadge
import zero.friends.gostopcalculator.ui.board.score.common.ResultSoftBlueBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCanvasBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreCardBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDarkBadge
import zero.friends.gostopcalculator.ui.board.score.common.ScoreDisabledBadgeBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreMutedText
import zero.friends.gostopcalculator.ui.board.score.common.ScorePrimaryRed
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSoftPinkBorder
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSubtleGray
import zero.friends.gostopcalculator.ui.board.score.common.ScoreSummaryCardBg
import zero.friends.gostopcalculator.ui.board.score.common.ScoreTextDark
import zero.friends.gostopcalculator.ui.common.BackHandler
import zero.friends.gostopcalculator.ui.common.CenterTextTopBar
import zero.friends.gostopcalculator.ui.common.GoStopButton
import zero.friends.gostopcalculator.ui.common.NagariFloatingStrip
import zero.friends.gostopcalculator.ui.common.RoundBox
import zero.friends.gostopcalculator.ui.dialog.BasicDialog
import zero.friends.gostopcalculator.ui.dialog.ItemActionBottomSheet
import zero.friends.gostopcalculator.ui.dialog.NagariResetBottomSheet
import zero.friends.gostopcalculator.ui.dialog.RenameDialog
import zero.friends.gostopcalculator.util.getMoneyColor
import zero.friends.gostopcalculator.util.separateComma

private data class RoundActionTarget(
    val roundId: Long,
    val roundNumber: Int,
    val roundName: String,
)

private sealed interface BoardEvent {


    object Back : BoardEvent
    object StartGame : BoardEvent
    class Detail(val roundId: Long) : BoardEvent
    class More(val target: RoundActionTarget) : BoardEvent
    object OpenCalculated : BoardEvent
    object OpenRule : BoardEvent
    object OpenManual : BoardEvent
    object OpenNagariSheet : BoardEvent
}

@Composable
fun BoardScreen(
    boardViewModel: BoardViewModel,
    onNext: (gameId: Long) -> Unit = {},
    onBack: () -> Unit = {},
    openDetailScreen: (gameId: Long, roundId: Long) -> Unit = { _, _ -> },
    openCalculated: (gameId: Long) -> Unit = {},
    openRule: (gameId: Long) -> Unit = {},
    openManual: () -> Unit = {},
    onBoardVisible: suspend (hasBlockingOverlay: () -> Boolean) -> Unit = {},
) {
    val scaffoldState = rememberScaffoldState()

    val uiState by boardViewModel.getUiState().collectAsState()
    var actionSheetRoundId by rememberSaveable { mutableStateOf<Long?>(null) }
    var lastSheetRoundId by rememberSaveable { mutableStateOf<Long?>(null) }
    var isNagariSheetVisible by rememberSaveable { mutableStateOf(false) }
    var lastNagariSheetStreak by rememberSaveable { mutableStateOf(0) }
    var renamingRoundId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingRoundId by rememberSaveable { mutableStateOf<Long?>(null) }
    val isScreenVisible = LocalScreenVisible.current

    LaunchedEffect(isScreenVisible) {
        if (isScreenVisible) {
            onBoardVisible {
                actionSheetRoundId != null ||
                    isNagariSheetVisible ||
                    renamingRoundId != null ||
                    deletingRoundId != null
            }
        }
    }

    val orderedRoundIds = remember(uiState.gameHistories) { uiState.gameHistories.keys.toList() }
    fun resolveRoundTarget(roundId: Long?): RoundActionTarget? {
        if (roundId == null) return null
        val index = orderedRoundIds.indexOf(roundId)
        if (index < 0) return null
        return RoundActionTarget(
            roundId = roundId,
            roundNumber = index + 1,
            roundName = uiState.roundNames[roundId].orEmpty(),
        )
    }

    val actionSheetRound = resolveRoundTarget(actionSheetRoundId)
    val sheetTarget = resolveRoundTarget(actionSheetRoundId ?: lastSheetRoundId)
    val renameTarget = resolveRoundTarget(renamingRoundId)

    BackHandler(enabled = actionSheetRound == null && !isNagariSheetVisible) {
        onBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoardScreen(
            scaffoldState = scaffoldState,
            uiState = uiState,
            isBottomSheetVisible = actionSheetRound != null || isNagariSheetVisible,
        ) { event ->
            if (actionSheetRound != null || isNagariSheetVisible) return@BoardScreen
            when (event) {
                BoardEvent.Back -> onBack()
                BoardEvent.StartGame -> onNext(uiState.game.id)
                is BoardEvent.Detail -> {
                    openDetailScreen(uiState.game.id, event.roundId)
                }

                is BoardEvent.More -> {
                    lastSheetRoundId = event.target.roundId
                    actionSheetRoundId = event.target.roundId
                }

                BoardEvent.OpenCalculated -> openCalculated(uiState.game.id)
                BoardEvent.OpenRule -> openRule(uiState.game.id)
                BoardEvent.OpenManual -> openManual()
                BoardEvent.OpenNagariSheet -> {
                    if (uiState.activeNagariStreak > 0) {
                        lastNagariSheetStreak = uiState.activeNagariStreak
                        isNagariSheetVisible = true
                    }
                }
            }
        }

        if (sheetTarget != null) {
            val defaultTitle = stringResource(Res.string.round_number_format, sheetTarget.roundNumber)
            val headerTitle = if (sheetTarget.roundName.isNotBlank()) {
                "$defaultTitle · ${sheetTarget.roundName}"
            } else {
                defaultTitle
            }
            ItemActionBottomSheet(
                visible = actionSheetRound != null,
                eyebrow = stringResource(Res.string.manage_round_label),
                title = headerTitle,
                detailLabel = stringResource(Res.string.detail_text),
                renameLabel = stringResource(Res.string.rename_round_action),
                deleteLabel = stringResource(Res.string.delete_round_action),
                deleteCautionLabel = stringResource(Res.string.delete_caution_badge),
                onDetail = {
                    if (actionSheetRoundId != null) {
                        val targetId = sheetTarget.roundId
                        actionSheetRoundId = null
                        openDetailScreen(uiState.game.id, targetId)
                    }
                },
                onRename = {
                    if (actionSheetRoundId != null) {
                        val targetId = sheetTarget.roundId
                        actionSheetRoundId = null
                        renamingRoundId = targetId
                    }
                },
                onDelete = {
                    if (actionSheetRoundId != null) {
                        val roundId = sheetTarget.roundId
                        actionSheetRoundId = null
                        deletingRoundId = roundId
                    }
                },
                onDismiss = { actionSheetRoundId = null },
            )
        }

        val resolvedSheetStreak = uiState.activeNagariStreak.takeIf { it > 0 } ?: lastNagariSheetStreak
        if (resolvedSheetStreak > 0) {
            NagariResetBottomSheet(
                visible = isNagariSheetVisible,
                streak = resolvedSheetStreak,
                onResetMultiplier = {
                    isNagariSheetVisible = false
                    boardViewModel.clearActiveNagariMultiplier()
                },
                onDismiss = { isNagariSheetVisible = false },
            )
        }
    }

    if (renameTarget != null) {
        val defaultTitle = stringResource(Res.string.round_number_format, renameTarget.roundNumber)
        RenameDialog(
            title = stringResource(Res.string.rename_round_action),
            badgeText = defaultTitle,
            initialValue = renameTarget.roundName,
            placeholder = stringResource(Res.string.rename_round_placeholder),
            helperText = stringResource(Res.string.rename_round_helper_format, defaultTitle),
            maxLength = BoardViewModel.MAX_ROUND_NAME_LENGTH,
            allowBlank = true,
            confirmText = stringResource(Res.string.rename_confirm),
            onConfirm = { newName ->
                boardViewModel.renameRound(renameTarget.roundId, newName)
                renamingRoundId = null
            },
            onDismiss = { renamingRoundId = null },
        )
    }

    if (deletingRoundId != null) {
        BasicDialog(
            onDismiss = {
                deletingRoundId = null
            },
            onClick = {
                val roundId = deletingRoundId
                deletingRoundId = null
                if (roundId != null) {
                    boardViewModel.deleteRound(roundId)
                }
            },
            confirmText = stringResource(Res.string.delete),
            titleText = stringResource(Res.string.delete_dialog_title)
        )
    }
}

@Composable
private fun BoardScreen(
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    uiState: BoardUiState = BoardUiState(),
    isBottomSheetVisible: Boolean = false,
    event: (BoardEvent) -> Unit = {},
) {
    val useNativeNavigation = LocalUseNativeNavigation.current
    val nativeTopBarHeight = if (useNativeNavigation) LocalNativeTopBarHeight.current else 0.dp
    val adSlotState = rememberGoStopNativeAdSlotState(GoStopAdPlacement.BOARD_IN_FEED)
    val historyListState = rememberLazyListState()
    val showTopGradient by remember { derivedStateOf { historyListState.canScrollBackward } }
    var isStartButtonVisible by remember { mutableStateOf(true) }
    val density = LocalDensity.current
    val hideThresholdPx = with(density) { 16.dp.roundToPx() }
    val showThresholdPx = with(density) { 12.dp.roundToPx() }

    LaunchedEffect(historyListState, hideThresholdPx, showThresholdPx) {
        var prevIndex = historyListState.firstVisibleItemIndex
        var prevOffset = historyListState.firstVisibleItemScrollOffset
        var accumulatedDelta = 0
        snapshotFlow {
            BoardScrollSnapshot(
                index = historyListState.firstVisibleItemIndex,
                offset = historyListState.firstVisibleItemScrollOffset,
                canBackward = historyListState.canScrollBackward,
                canForward = historyListState.canScrollForward,
                isScrolling = historyListState.isScrollInProgress,
            )
        }.collect { snapshot ->
            if (!snapshot.canBackward || !snapshot.canForward) {
                isStartButtonVisible = true
                accumulatedDelta = 0
                prevIndex = snapshot.index
                prevOffset = snapshot.offset
                return@collect
            }

            if (!snapshot.isScrolling) {
                accumulatedDelta = 0
                prevIndex = snapshot.index
                prevOffset = snapshot.offset
                return@collect
            }

            if (snapshot.index != prevIndex) {
                isStartButtonVisible = snapshot.index < prevIndex
                accumulatedDelta = 0
            } else {
                val delta = snapshot.offset - prevOffset
                if (delta != 0) {
                    accumulatedDelta = if ((accumulatedDelta > 0 && delta < 0) || (accumulatedDelta < 0 && delta > 0)) {
                        delta
                    } else {
                        accumulatedDelta + delta
                    }
                    if (accumulatedDelta > hideThresholdPx) {
                        isStartButtonVisible = false
                        accumulatedDelta = 0
                    } else if (accumulatedDelta < -showThresholdPx) {
                        isStartButtonVisible = true
                        accumulatedDelta = 0
                    }
                }
            }
            prevIndex = snapshot.index
            prevOffset = snapshot.offset
        }
    }

    val revealProgressState = animateFloatAsState(
        targetValue = if (isStartButtonVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (isStartButtonVisible) 320 else 240,
            easing = FastOutSlowInEasing,
        ),
        label = "start_button_circular_reveal",
    )

    Scaffold(
        scaffoldState = scaffoldState,
        backgroundColor = ScoreCanvasBg,
        topBar = {
            CenterTextTopBar(
                text = uiState.game.name,
                onBack = { event(BoardEvent.Back) },
                isRed = false,
                actionText = stringResource(Res.string.rule_title_text),
                onAction = { event(BoardEvent.OpenRule) },
                swipeBackEnabled = !isBottomSheetVisible,
            )
        }
    ) { innerPadding ->
        val bottomNavInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val hasNagariStrip = uiState.activeNagariStreak > 0
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(ScoreCanvasBg),
        ) {
            if (hasNagariStrip) {
                val nextMult = calculateNagariMultiplier(uiState.activeNagariStreak)
                val stripText = if (uiState.activeNagariStreak == 1) {
                    stringResource(Res.string.nagari_board_strip_single, nextMult)
                } else {
                    stringResource(
                        Res.string.nagari_board_strip_streak_format,
                        uiState.activeNagariStreak,
                        nextMult,
                    )
                }
                NagariFloatingStrip(
                    text = stripText,
                    moreContentDescription = stringResource(Res.string.nagari_board_strip_more_cd),
                    onClickMore = { event(BoardEvent.OpenNagariSheet) },
                    modifier = Modifier.padding(top = nativeTopBarHeight),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val histories = remember(uiState.gameHistories) { uiState.gameHistories.toList().asReversed() }
                LazyColumn(
                    state = historyListState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(
                        top = if (hasNagariStrip) 12.dp else 14.dp + nativeTopBarHeight,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 88.dp + bottomNavInset,
                    )
                ) {
                item(key = "income_history", contentType = "income_history") {
                    IncomeHistory(
                        players = uiState.playerResults,
                        onClickCalculated = { event(BoardEvent.OpenCalculated) }
                    )
                }

                if (adSlotState.isLoaded) {
                    item(key = "board_native_ad", contentType = "native_ad") {
                        GoStopNativeAdCard(state = adSlotState)
                    }
                }

                item(key = "history_header", contentType = "history_header") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.game_history),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoreTextDark,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(CircleShape)
                                .testTag("board_manual_button")
                                .clickable(role = Role.Button, onClick = { event(BoardEvent.OpenManual) }),
                            shape = CircleShape,
                            color = ScoreDarkBadge,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_menu_book),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.manual_entry_board),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                when {
                    !uiState.isHistoriesLoaded -> Unit
                    uiState.gameHistories.isEmpty() -> {
                        item(key = "empty_history", contentType = "empty_history") {
                            EmptyRoundCard()
                        }
                    }

                    else -> {
                        itemsIndexed(
                            items = histories,
                            key = { _, (roundId, _) -> roundId },
                            contentType = { _, _ -> "round_box" },
                        ) { index, (roundId, gamer) ->
                            val roundIndex = uiState.gameHistories.size - index - 1
                            val round = uiState.roundsById[roundId]
                            val customName = round?.name ?: uiState.roundNames[roundId].orEmpty()
                            RoundBox(
                                index = roundIndex,
                                roundName = customName,
                                isNagari = round?.isNagari ?: false,
                                nagariStreak = round?.nagariStreak ?: 0,
                                gamers = gamer,
                                onClickDetail = { event(BoardEvent.Detail(roundId)) },
                                onClickMore = {
                                    event(
                                        BoardEvent.More(
                                            RoundActionTarget(
                                                roundId = roundId,
                                                roundNumber = roundIndex + 1,
                                                roundName = customName,
                                            )
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }

            if (showTopGradient && !useNativeNavigation) {
                val topGradientColor = ScoreCanvasBg
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    topGradientColor,
                                    topGradientColor.copy(alpha = 0f)
                                )
                            )
                        )
                )
            }

            FloatingStartGameButton(
                visible = isStartButtonVisible,
                revealProgressState = revealProgressState,
                buttonText = stringResource(Res.string.start_game),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
                onClick = { event(BoardEvent.StartGame) },
            )
            }
        }
    }
}

private data class BoardScrollSnapshot(
    val index: Int,
    val offset: Int,
    val canBackward: Boolean,
    val canForward: Boolean,
    val isScrolling: Boolean,
)

@Composable
private fun FloatingStartGameButton(
    visible: Boolean,
    revealProgressState: State<Float>,
    buttonText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isMounted by remember { derivedStateOf { revealProgressState.value > 0.01f } }
    if (!isMounted) return

    val isInteractive by remember(visible) {
        derivedStateOf { visible && revealProgressState.value >= 0.7f }
    }
    val revealPath = remember { Path() }

    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = (revealProgressState.value * 2.5f).coerceIn(0f, 1f)
            }
            .drawWithContent {
                val progress = revealProgressState.value.coerceIn(0f, 1f)
                if (progress >= 0.999f) {
                    drawContent()
                } else {
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val radius = hypot(centerX, centerY) * progress
                    revealPath.rewind()
                    revealPath.addOval(
                        Rect(
                            left = centerX - radius,
                            top = centerY - radius,
                            right = centerX + radius,
                            bottom = centerY + radius,
                        )
                    )
                    clipPath(revealPath) {
                        this@drawWithContent.drawContent()
                    }
                }
            },
    ) {
        val buttonModifier = Modifier.padding(top = 10.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
        if (isInteractive) {
            GoStopButton(
                modifier = buttonModifier,
                text = buttonText,
                buttonEnabled = true,
                onClick = onClick,
            )
        } else {
            // 전환 중에는 포인터 소비 없이 동일 외형만 그려 뒤쪽 라운드 카드 터치 씹힘과 조기 클릭을 방지
            Surface(
                modifier = buttonModifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 36.dp),
                shape = RoundedCornerShape(100.dp),
                color = ScorePrimaryRed,
                elevation = 2.dp,
            ) {
                Text(
                    text = buttonText,
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyRoundCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_error_outline_black),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.empty_game_log),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ScoreTextDark,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.info_game_start),
                fontSize = 12.5.sp,
                color = ScoreMutedText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun IncomeHistory(
    modifier: Modifier = Modifier,
    players: List<PlayerResult> = emptyList(),
    onClickCalculated: () -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.income_history),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScoreTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onClickCalculated),
                    shape = CircleShape,
                    color = ScoreSoftPinkBg,
                    border = BorderStroke(1.dp, ScoreSoftPinkBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(Res.string.calculate_history),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ScorePrimaryRed,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            if (players.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val rows = remember(players) { players.chunked(2) }
                    rows.forEachIndexed { rowIdx, rowPlayers ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowPlayers.forEachIndexed { colIdx, item ->
                                val playerIndex = rowIdx * 2 + colIdx
                                val stableKey = item.playerId.takeIf { it != 0L } ?: "idx:$playerIndex:${item.name}"
                                key(stableKey) {
                                    IncomePlayerTile(
                                        modifier = Modifier.weight(1f),
                                        index = playerIndex,
                                        playerResult = item,
                                    )
                                }
                            }
                            if (rowPlayers.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomePlayerTile(
    modifier: Modifier = Modifier,
    index: Int,
    playerResult: PlayerResult,
) {
    val won = stringResource(Res.string.won)
    val account = playerResult.account
    val accountText = remember(account, won) {
        if (account > 0) "+${account.separateComma()}$won" else "${account.separateComma()}$won"
    }
    val (badgeBg, badgeText) = when {
        account > 0 -> ScoreSoftPinkBg to ScorePrimaryRed
        account < 0 -> ResultSoftBlueBg to Blue
        else -> ScoreDisabledBadgeBg to ScoreSubtleGray
    }
    val amountColor = if (account == 0) ScoreSubtleGray else account.getMoneyColor()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(12.dp),
        color = ScoreSummaryCardBg,
        border = BorderStroke(1.dp, ScoreCardBorder),
        elevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
            ) {
                PlayerIndexBadge(
                    index = index,
                    containerColor = badgeBg,
                    textColor = badgeText,
                    size = 20.dp,
                    fontSize = 10.sp,
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = playerResult.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ScoreTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = accountText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
