package zero.friends.domain.usecase.round

import zero.friends.domain.model.Player
import zero.friends.domain.repository.GamerRepository
import zero.friends.domain.repository.RoundRepository
import zero.friends.domain.util.Inject

class CreateNewRoundUseCase @Inject constructor(
    private val gamerRepository: GamerRepository,
    private val roundRepository: RoundRepository
) {
    suspend operator fun invoke(
        gameId: Long,
        selectedPlayers: List<Player>
    ): Long {
        val roundId = roundRepository.createNewRound(gameId)
        val orderedPlayers = selectedPlayers.sortedBy { if (it.id > 0L) it.id else Long.MAX_VALUE }
        orderedPlayers.forEach { player ->
            gamerRepository.createGamer(gameId, roundId, player)
        }
        return roundId
    }
}