package zero.friends.gostopcalculator.ui.board.main

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import zero.friends.domain.model.Game
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Player
import zero.friends.domain.model.Round
import zero.friends.domain.repository.GameRepository
import zero.friends.domain.repository.PlayerRepository
import zero.friends.domain.repository.RoundRepository
import zero.friends.domain.usecase.ObservePlayerResultsUseCase
import zero.friends.domain.usecase.round.ObserveRoundListUseCase
import zero.friends.domain.mock.MockGamerRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class BoardViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeGameRepository(initialGame: Game) : GameRepository {
        val gameFlow = MutableStateFlow(initialGame)

        override suspend fun newGame(name: String, createdAt: String): Long = gameFlow.value.id
        override suspend fun deleteGame(gameId: Long) = Unit
        override fun observeGameList(): Flow<List<Game>> = gameFlow.map { listOf(it) }
        override suspend fun getGame(gameId: Long): Game = gameFlow.value
        override fun observeGame(gameId: Long): Flow<Game> = gameFlow
        override suspend fun updateGameName(gameId: Long, name: String) {
            if (gameFlow.value.id == gameId) {
                gameFlow.value = gameFlow.value.copy(name = name)
            }
        }
        override suspend fun updateGameOrder(orderedGameIds: List<Long>) = Unit
    }

    private class FakeRoundRepository(initialRounds: List<Round>) : RoundRepository {
        val roundsFlow = MutableStateFlow(initialRounds)

        override fun observeAllRound(gameId: Long): Flow<List<Round>> =
            roundsFlow.map { list -> list.filter { it.gameId == gameId } }

        override fun observeRound(roundId: Long): Flow<List<Gamer>> =
            MutableStateFlow(emptyList())

        override suspend fun createNewRound(gameId: Long): Long = 1L

        override suspend fun deleteRound(roundId: Long) {
            roundsFlow.value = roundsFlow.value.filterNot { it.id == roundId }
        }

        override suspend fun getRound(roundId: Long): Round? =
            roundsFlow.value.firstOrNull { it.id == roundId }

        override fun observeRoundMeta(roundId: Long): Flow<Round?> =
            roundsFlow.map { list -> list.firstOrNull { it.id == roundId } }

        override suspend fun updateRoundName(roundId: Long, name: String) {
            roundsFlow.value = roundsFlow.value.map { round ->
                if (round.id == roundId) round.copy(name = name) else round
            }
        }

        override suspend fun updateRoundNagari(roundId: Long, isNagari: Boolean, nagariStreak: Int) {
            roundsFlow.value = roundsFlow.value.map { round ->
                if (round.id == roundId) {
                    round.copy(isNagari = isNagari, nagariStreak = nagariStreak)
                } else {
                    round
                }
            }
        }
    }

    private class FakePlayerRepository(private val players: List<Player>) : PlayerRepository {
        override suspend fun deletePlayer(gameId: Long, player: Player) = Unit
        override suspend fun getPlayers(gameId: Long): List<Player> = players
        override suspend fun editPlayer(gameId: Long, player: Player, editPlayer: Player) = Unit
        override suspend fun isExistPlayer(gameId: Long, name: String): Boolean = false
        override suspend fun addPlayers(gameId: Long, players: List<Player>) = Unit
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `renameRound sets custom name, enforces 20-char limit, and clears back to default on blank`() {
        val gameId = 1L
        val gameRepo = FakeGameRepository(Game(id = gameId, name = "테스트 판"))
        val roundRepo = FakeRoundRepository(
            listOf(
                Round(id = 10L, gameId = gameId, name = ""),
                Round(id = 11L, gameId = gameId, name = ""),
            )
        )
        val gamerRepo = MockGamerRepository()
        val playerRepo = FakePlayerRepository(listOf(Player(id = 1L, name = "P1")))

        val viewModel = BoardViewModel(
            gameId = gameId,
            gameRepository = gameRepo,
            observePlayerResultsUseCase = ObservePlayerResultsUseCase(playerRepo, gamerRepo),
            observeRoundListUseCase = ObserveRoundListUseCase(gamerRepo),
            roundRepository = roundRepo,
        )

        assertEquals("", viewModel.getUiState().value.roundNames[10L])

        // 앞뒤 공백·개행 제거 후 커스텀 이름 반영
        viewModel.renameRound(10L, "  광박 대역전판\n  ")
        assertEquals("광박 대역전판", viewModel.getUiState().value.roundNames[10L])

        // 20자 초과 절단 검증
        viewModel.renameRound(11L, "1234567890123456789012345")
        assertEquals("12345678901234567890", viewModel.getUiState().value.roundNames[11L])

        // 공백/빈 문자열 저장 시 기본 이름("")으로 초기화
        viewModel.renameRound(10L, "   ")
        assertEquals("", viewModel.getUiState().value.roundNames[10L])

        // 최대 길이 직전 후행 공백은 trimEnd 처리되며, deleteRound 시 roundNames에서도 함께 제거된다.
        viewModel.renameRound(10L, "1234567890123456789   x")
        assertEquals("1234567890123456789", viewModel.getUiState().value.roundNames[10L])

        viewModel.deleteRound(10L)
        assertEquals(null, viewModel.getUiState().value.roundNames[10L])
        assertEquals("12345678901234567890", viewModel.getUiState().value.roundNames[11L])
    }

    @Test
    fun `playerResults preserves repository order and propagates playerId alongside rounds`() {
        val gameId = 2L
        val gameRepo = FakeGameRepository(Game(id = gameId, name = "순서 보드 테스트"))
        val roundRepo = FakeRoundRepository(
            listOf(
                Round(id = 100L, gameId = gameId, name = "첫 판"),
            )
        )
        val players = listOf(
            Player(id = 11L, name = "플레이어 1", gameId = gameId),
            Player(id = 22L, name = "플레이어 2", gameId = gameId),
            Player(id = 33L, name = "플레이어 3", gameId = gameId),
        )
        val gamerRepo = MockGamerRepository().apply {
            setAllGamers(
                listOf(
                    Gamer(id = 1L, roundId = 100L, playerId = 11L, name = "플레이어 1", gameId = gameId, account = 1400),
                    Gamer(id = 2L, roundId = 100L, playerId = 33L, name = "플레이어 3", gameId = gameId, account = -1400),
                )
            )
        }

        val viewModel = BoardViewModel(
            gameId = gameId,
            gameRepository = gameRepo,
            observePlayerResultsUseCase = ObservePlayerResultsUseCase(FakePlayerRepository(players), gamerRepo),
            observeRoundListUseCase = ObserveRoundListUseCase(gamerRepo),
            roundRepository = roundRepo,
        )

        val state = viewModel.getUiState().value
        assertEquals(listOf(11L, 22L, 33L), state.playerResults.map { it.playerId })
        assertEquals(listOf(1400, 0, -1400), state.playerResults.map { it.account })
        assertEquals(listOf(11L, 33L), state.gameHistories[100L]?.map { it.playerId })
        assertEquals("첫 판", state.roundNames[100L])
        assertEquals(true, state.isHistoriesLoaded)
    }

    @Test
    fun `isHistoriesLoaded stays false until initial upstream emissions arrive and becomes true even on empty rounds`() = runTest {
        val gameId = 3L
        val deferredRounds = MutableSharedFlow<List<Round>>(replay = 0)
        val pendingRoundRepo = object : RoundRepository {
            override fun observeAllRound(gameId: Long): Flow<List<Round>> = deferredRounds
            override fun observeRound(roundId: Long): Flow<List<Gamer>> = MutableStateFlow(emptyList())
            override suspend fun createNewRound(gameId: Long): Long = 1L
            override suspend fun deleteRound(roundId: Long) = Unit
            override suspend fun getRound(roundId: Long): Round? = null
            override fun observeRoundMeta(roundId: Long): Flow<Round?> = MutableStateFlow(null)
            override suspend fun updateRoundName(roundId: Long, name: String) = Unit
            override suspend fun updateRoundNagari(roundId: Long, isNagari: Boolean, nagariStreak: Int) = Unit
        }
        val viewModel = BoardViewModel(
            gameId = gameId,
            gameRepository = FakeGameRepository(Game(id = gameId, name = "초기 로딩 테스트")),
            observePlayerResultsUseCase = ObservePlayerResultsUseCase(
                FakePlayerRepository(listOf(Player(id = 1L, name = "플레이어 1", gameId = gameId))),
                MockGamerRepository(),
            ),
            observeRoundListUseCase = ObserveRoundListUseCase(MockGamerRepository()),
            roundRepository = pendingRoundRepo,
        )

        // 첫 DB 스냅샷 도착 전에는 빈 화면(EmptyRoundCard)을 성급히 띄우지 않도록 false 유지
        assertEquals(false, viewModel.getUiState().value.isHistoriesLoaded)

        // 0건 방출(새 게임) 시에도 로드 완료 상태로 전환되어야 EmptyRoundCard가 정상 노출된다
        deferredRounds.emit(emptyList())
        assertEquals(true, viewModel.getUiState().value.isHistoriesLoaded)
    }

    @Test
    fun `activeNagariStreak reflects latest completed Nagari round and clearActiveNagariMultiplier resets only streak`() =
        runTest {
            val gameId = 4L
            val gameRepo = FakeGameRepository(Game(id = gameId, name = "나가리 보드 테스트"))
            val roundRepo = FakeRoundRepository(
                listOf(
                    Round(id = 19L, gameId = gameId, isNagari = true, nagariStreak = 1),
                    Round(id = 20L, gameId = gameId, isNagari = true, nagariStreak = 2),
                )
            )
            val players = listOf(
                Player(id = 1L, name = "플레이어 1", gameId = gameId),
                Player(id = 2L, name = "플레이어 2", gameId = gameId),
            )
            val gamerRepo = MockGamerRepository().apply {
                setAllGamers(
                    listOf(
                        Gamer(id = 1L, roundId = 19L, playerId = 1L, name = "플레이어 1", gameId = gameId),
                        Gamer(id = 2L, roundId = 19L, playerId = 2L, name = "플레이어 2", gameId = gameId),
                        Gamer(id = 3L, roundId = 20L, playerId = 1L, name = "플레이어 1", gameId = gameId, account = 500),
                        Gamer(id = 4L, roundId = 20L, playerId = 2L, name = "플레이어 2", gameId = gameId, account = -500),
                    )
                )
            }

            val viewModel = BoardViewModel(
                gameId = gameId,
                gameRepository = gameRepo,
                observePlayerResultsUseCase = ObservePlayerResultsUseCase(FakePlayerRepository(players), gamerRepo),
                observeRoundListUseCase = ObserveRoundListUseCase(gamerRepo),
                roundRepository = roundRepo,
            )

            assertEquals(2, viewModel.getUiState().value.activeNagariStreak)
            assertEquals(2, viewModel.getUiState().value.roundsById[20L]?.nagariStreak)

            viewModel.clearActiveNagariMultiplier()
            assertEquals(0, viewModel.getUiState().value.activeNagariStreak)
            assertEquals(0, viewModel.getUiState().value.roundsById[20L]?.nagariStreak)
            assertEquals(true, viewModel.getUiState().value.roundsById[20L]?.isNagari)
            // 기존 정산된 광값·뻑 금액(account)은 유지
            assertEquals(listOf(500, -500), viewModel.getUiState().value.playerResults.map { it.account })
        }

    @Test
    fun `deleteRound recalculates remaining Nagari round streaks and updates repository`() =
        runTest {
            val gameId = 5L
            val gameRepo = FakeGameRepository(Game(id = gameId, name = "나가리 삭제 재계산 테스트"))
            val roundRepo = FakeRoundRepository(
                listOf(
                    Round(id = 1L, gameId = gameId, isNagari = true, nagariStreak = 1),
                    Round(id = 2L, gameId = gameId, isNagari = true, nagariStreak = 2),
                )
            )
            val players = listOf(
                Player(id = 1L, name = "플레이어 1", gameId = gameId),
                Player(id = 2L, name = "플레이어 2", gameId = gameId),
            )
            val gamerRepo = MockGamerRepository().apply {
                setAllGamers(
                    listOf(
                        Gamer(id = 1L, roundId = 1L, playerId = 1L, name = "플레이어 1", gameId = gameId),
                        Gamer(id = 2L, roundId = 1L, playerId = 2L, name = "플레이어 2", gameId = gameId),
                        Gamer(id = 3L, roundId = 2L, playerId = 1L, name = "플레이어 1", gameId = gameId),
                        Gamer(id = 4L, roundId = 2L, playerId = 2L, name = "플레이어 2", gameId = gameId),
                    )
                )
            }
            val viewModel = BoardViewModel(
                gameId = gameId,
                gameRepository = gameRepo,
                observePlayerResultsUseCase = ObservePlayerResultsUseCase(FakePlayerRepository(players), gamerRepo),
                observeRoundListUseCase = ObserveRoundListUseCase(gamerRepo),
                roundRepository = roundRepo,
            )
            assertEquals(2, viewModel.getUiState().value.activeNagariStreak)

            // 1라운드 삭제 시 남은 2라운드는 1연속 나가리로 재계산되어야 함
            viewModel.deleteRound(1L)
            assertEquals(1, viewModel.getUiState().value.activeNagariStreak)
            assertEquals(1, viewModel.getUiState().value.roundsById[2L]?.nagariStreak)
            assertEquals(1, roundRepo.getRound(2L)?.nagariStreak)
        }
}
