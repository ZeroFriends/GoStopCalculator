package zero.friends.domain.usecase.round

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import zero.friends.domain.mock.MockGamerRepository
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Player
import zero.friends.domain.model.Round
import zero.friends.domain.repository.RoundRepository

class CreateNewRoundUseCaseTest {

    private class FakeRoundRepository(private val nextRoundId: Long = 10L) : RoundRepository {
        override fun observeAllRound(gameId: Long): Flow<List<Round>> = emptyFlow()
        override fun observeRound(roundId: Long): Flow<List<Gamer>> = emptyFlow()
        override suspend fun createNewRound(gameId: Long): Long = nextRoundId
        override suspend fun deleteRound(roundId: Long) = Unit
        override suspend fun getRound(roundId: Long): Round? = null
        override fun observeRoundMeta(roundId: Long): Flow<Round?> = emptyFlow()
        override suspend fun updateRoundName(roundId: Long, name: String) = Unit
        override suspend fun updateRoundNagari(roundId: Long, isNagari: Boolean, nagariStreak: Int) = Unit
    }

    @Test
    fun `양수 playerId 목록을 비정렬 순서로 전달해도 id 오름차순으로 게이머가 생성된다`() = runTest {
        val gamerRepository = MockGamerRepository()
        val useCase = CreateNewRoundUseCase(gamerRepository, FakeRoundRepository(nextRoundId = 77L))

        val selected = listOf(
            Player(id = 40L, name = "플레이어 4"),
            Player(id = 10L, name = "플레이어 1"),
            Player(id = 30L, name = "플레이어 3"),
            Player(id = 20L, name = "플레이어 2"),
        )

        val roundId = useCase(gameId = 1L, selectedPlayers = selected)
        assertEquals(77L, roundId)
        assertEquals(
            listOf(10L, 20L, 30L, 40L),
            gamerRepository.getRoundGamers(77L).map { it.playerId },
        )
    }

    @Test
    fun `레거시 0L과 양수 id가 섞여도 양수가 앞, 0L이 뒤에 정렬된다`() = runTest {
        val gamerRepository = MockGamerRepository()
        val useCase = CreateNewRoundUseCase(gamerRepository, FakeRoundRepository(nextRoundId = 88L))

        val selected = listOf(
            Player(id = 0L, name = "레거시"),
            Player(id = 25L, name = "플레이어 2"),
            Player(id = 5L, name = "플레이어 1"),
        )

        useCase(gameId = 1L, selectedPlayers = selected)
        assertEquals(
            listOf(5L, 25L, 0L),
            gamerRepository.getRoundGamers(88L).map { it.playerId },
        )
    }
}
