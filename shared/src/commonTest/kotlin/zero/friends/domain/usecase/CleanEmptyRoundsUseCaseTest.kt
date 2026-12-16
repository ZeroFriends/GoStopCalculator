package zero.friends.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import zero.friends.domain.mock.MockGamerRepository
import zero.friends.domain.model.Game
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Round
import zero.friends.domain.model.ScoreOption
import zero.friends.domain.model.SellerOption
import zero.friends.domain.model.WinnerOption
import zero.friends.domain.repository.GameRepository
import zero.friends.domain.repository.RoundRepository

class CleanEmptyRoundsUseCaseTest {

    private class FakeGameRepository(private val games: List<Game>) : GameRepository {
        override suspend fun newGame(name: String, createdAt: String): Long = 1L
        override suspend fun deleteGame(gameId: Long) = Unit
        override fun observeGameList(): Flow<List<Game>> = MutableStateFlow(games)
        override suspend fun getGame(gameId: Long): Game = games.first()
        override fun observeGame(gameId: Long): Flow<Game> = emptyFlow()
        override suspend fun updateGameName(gameId: Long, name: String) = Unit
        override suspend fun updateGameOrder(orderedGameIds: List<Long>) = Unit
    }

    private class FakeRoundRepository(initialRounds: List<Round>) : RoundRepository {
        private val rounds = initialRounds.toMutableList()
        val deletedIds = mutableListOf<Long>()

        override fun observeAllRound(gameId: Long): Flow<List<Round>> =
            MutableStateFlow(rounds.filter { it.gameId == gameId })

        override fun observeRound(roundId: Long): Flow<List<Gamer>> = emptyFlow()
        override suspend fun createNewRound(gameId: Long): Long = 1L
        override suspend fun deleteRound(roundId: Long) {
            deletedIds += roundId
            rounds.removeAll { it.id == roundId }
        }
        override suspend fun getRound(roundId: Long): Round? = rounds.firstOrNull { it.id == roundId }
        override fun observeRoundMeta(roundId: Long): Flow<Round?> = emptyFlow()
        override suspend fun updateRoundName(roundId: Long, name: String) = Unit
        override suspend fun updateRoundNagari(roundId: Long, isNagari: Boolean, nagariStreak: Int) = Unit
    }

    @Test
    fun `순수 무승부 및 완료 라운드는 보존하고 미완료·빈 라운드만 정리한다`() = runTest {
        val gameId = 1L
        val rounds = listOf(
            // 10: 순수 무승부 나가리 -> 보존
            Round(id = 10L, gameId = gameId, isNagari = true, nagariStreak = 1),
            // 11: 게이머 없는 빈 라운드 (isNagari = false) -> 삭제
            Round(id = 11L, gameId = gameId, isNagari = false, nagariStreak = 0),
            // 12: 0원 규칙으로 승자(0점 1고)만 있는 완료 판 -> 보존 (isCompletedRound == true)
            Round(id = 12L, gameId = gameId, isNagari = false, nagariStreak = 0),
            // 13: 0원 규칙 삼연뻑 완료 판 -> 보존
            Round(id = 13L, gameId = gameId, isNagari = false, nagariStreak = 0),
            // 14: 광팔기만 입력되고 정산되지 않은 미완료 라운드 -> 삭제
            Round(id = 14L, gameId = gameId, isNagari = false, nagariStreak = 0),
            // 15: 게이머가 아예 없는 고아 나가리 라운드 -> 삭제
            Round(id = 15L, gameId = gameId, isNagari = true, nagariStreak = 2),
        )
        val roundRepo = FakeRoundRepository(rounds)
        val gamerRepo = MockGamerRepository().apply {
            setRoundGamers(
                10L,
                listOf(
                    Gamer(id = 1L, roundId = 10L, playerId = 1L, gameId = gameId, name = "A"),
                    Gamer(id = 2L, roundId = 10L, playerId = 2L, gameId = gameId, name = "B"),
                ),
            )
            setRoundGamers(
                11L,
                listOf(
                    Gamer(id = 3L, roundId = 11L, playerId = 1L, gameId = gameId, name = "A"),
                    Gamer(id = 4L, roundId = 11L, playerId = 2L, gameId = gameId, name = "B"),
                ),
            )
            setRoundGamers(
                12L,
                listOf(
                    Gamer(id = 5L, roundId = 12L, playerId = 1L, gameId = gameId, name = "A", go = 1, winnerOption = WinnerOption.Winner),
                    Gamer(id = 6L, roundId = 12L, playerId = 2L, gameId = gameId, name = "B"),
                ),
            )
            setRoundGamers(
                13L,
                listOf(
                    Gamer(id = 7L, roundId = 13L, playerId = 1L, gameId = gameId, name = "A", scoreOption = listOf(ScoreOption.ThreeFuck)),
                    Gamer(id = 8L, roundId = 13L, playerId = 2L, gameId = gameId, name = "B"),
                ),
            )
            setRoundGamers(
                14L,
                listOf(
                    Gamer(id = 9L, roundId = 14L, playerId = 1L, gameId = gameId, name = "A", score = 2, sellerOption = SellerOption.Seller),
                    Gamer(id = 10L, roundId = 14L, playerId = 2L, gameId = gameId, name = "B"),
                ),
            )
        }

        val deletedCount = CleanEmptyRoundsUseCase(
            gameRepository = FakeGameRepository(listOf(Game(id = gameId, name = "정리 테스트"))),
            roundRepository = roundRepo,
            gamerRepository = gamerRepo,
        )()

        assertEquals(3, deletedCount)
        assertEquals(listOf(11L, 14L, 15L), roundRepo.deletedIds)
    }
}
