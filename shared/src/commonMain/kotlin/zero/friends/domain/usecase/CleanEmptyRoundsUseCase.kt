package zero.friends.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull
import me.tatarka.inject.annotations.Inject
import zero.friends.domain.repository.GameRepository
import zero.friends.domain.repository.GamerRepository
import zero.friends.domain.repository.RoundRepository
import zero.friends.domain.usecase.round.isCompletedRound

@Inject
class CleanEmptyRoundsUseCase(
    private val gameRepository: GameRepository,
    private val roundRepository: RoundRepository,
    private val gamerRepository: GamerRepository
) {
    suspend operator fun invoke(): Int {
        var deletedCount = 0
        try {
            val games = gameRepository.observeGameList().firstOrNull() ?: emptyList()
            games.forEach { game ->
                val rounds = roundRepository.observeAllRound(game.id).firstOrNull() ?: emptyList()
                rounds.forEach { round ->
                    val gamers = gamerRepository.getRoundGamers(round.id)
                    val shouldDeleteRound = !round.isCompletedRound(gamers)

                    if (shouldDeleteRound) {
                        roundRepository.deleteRound(round.id)
                        deletedCount++
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // ignore
        }
        return deletedCount
    }
}
