package zero.friends.gostopcalculator.ui.board.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import zero.friends.domain.model.Game
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.PlayerResult
import zero.friends.domain.model.Round
import zero.friends.domain.repository.GameRepository
import zero.friends.domain.repository.RoundRepository
import zero.friends.domain.usecase.ObservePlayerResultsUseCase
import zero.friends.domain.usecase.round.ObserveRoundListUseCase
import zero.friends.domain.usecase.round.resolveActiveNagariStreak
import zero.friends.domain.usecase.round.resolveEffectiveNagariStreaks
import zero.friends.domain.usecase.round.resolveLatestActiveNagariRound

data class BoardUiState(
    val game: Game = Game(),
    val gameHistories: Map<Long, List<Gamer>> = emptyMap(),
    val roundNames: Map<Long, String> = emptyMap(),
    val roundsById: Map<Long, Round> = emptyMap(),
    val activeNagariStreak: Int = 0,
    val playerResults: List<PlayerResult> = emptyList(),
    val isHistoriesLoaded: Boolean = false,
)

class BoardViewModel @Inject constructor(
    @Assisted private val gameId: Long,
    private val gameRepository: GameRepository,
    private val observePlayerResultsUseCase: ObservePlayerResultsUseCase,
    private val observeRoundListUseCase: ObserveRoundListUseCase,
    private val roundRepository: RoundRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BoardUiState(Game(gameId)))
    fun getUiState() = _uiState.asStateFlow()

    private val roundMutationMutex = Mutex()

    init {
        viewModelScope.launch {
            combine(
                observePlayerResultsUseCase(gameId),
                observeRoundListUseCase.invoke(gameId),
                roundRepository.observeAllRound(gameId),
            ) { playerList, roundLists, rounds ->
                Triple(playerList, roundLists, rounds)
            }
                .onEach { (playerList, roundLists, rounds) ->
                    val effectiveStreaks = resolveEffectiveNagariStreaks(
                        rounds = rounds,
                        gamersByRoundId = roundLists,
                    )
                    val normalizedRounds = rounds.map { round ->
                        if (round.isNagari) {
                            round.copy(nagariStreak = effectiveStreaks[round.id] ?: round.nagariStreak)
                        } else {
                            round
                        }
                    }
                    val roundsMap = normalizedRounds.associateBy { it.id }
                    val names = normalizedRounds.associate { it.id to it.name }
                    val activeStreak = resolveActiveNagariStreak(
                        rounds = normalizedRounds,
                        gamersByRoundId = roundLists,
                    )
                    _uiState.update { state ->
                        state.copy(
                            playerResults = playerList,
                            gameHistories = roundLists,
                            roundNames = names,
                            roundsById = roundsMap,
                            activeNagariStreak = activeStreak,
                            isHistoriesLoaded = true,
                        )
                    }
                }
                .launchIn(this)
        }

        gameRepository.observeGame(gameId)
            .onEach { game ->
                _uiState.update {
                    it.copy(game = game)
                }
            }.launchIn(viewModelScope)
    }

    fun clearActiveNagariMultiplier() {
        viewModelScope.launch {
            withContext(NonCancellable) {
                roundMutationMutex.withLock {
                    val latestRounds = roundRepository.observeAllRound(gameId).firstOrNull().orEmpty()
                        .ifEmpty { _uiState.value.roundsById.values.toList() }
                    val targetRound = resolveLatestActiveNagariRound(
                        rounds = latestRounds,
                        gamersByRoundId = _uiState.value.gameHistories,
                    ) ?: return@withLock
                    roundRepository.updateRoundNagari(
                        roundId = targetRound.id,
                        isNagari = true,
                        nagariStreak = 0,
                    )
                }
            }
        }
    }

    fun deleteRound(roundId: Long) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                roundMutationMutex.withLock {
                    roundRepository.deleteRound(roundId)
                    val remainingRounds = roundRepository.observeAllRound(gameId).firstOrNull().orEmpty()
                        .filterNot { it.id == roundId }
                    val remainingGamersByRound = _uiState.value.gameHistories - roundId
                    val recalculatedStreaks = resolveEffectiveNagariStreaks(
                        rounds = remainingRounds,
                        gamersByRoundId = remainingGamersByRound,
                    )
                    remainingRounds.forEach { round ->
                        if (round.isNagari) {
                            val updatedStreak = recalculatedStreaks[round.id] ?: 0
                            if (round.nagariStreak != updatedStreak) {
                                roundRepository.updateRoundNagari(
                                    roundId = round.id,
                                    isNagari = true,
                                    nagariStreak = updatedStreak,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun renameRound(roundId: Long, name: String) {
        val normalized = name
            .replace("\r", "")
            .replace("\n", " ")
            .trim()
            .take(MAX_ROUND_NAME_LENGTH)
            .trimEnd()
        viewModelScope.launch {
            roundRepository.updateRoundName(roundId, normalized)
        }
    }

    companion object {
        const val MAX_ROUND_NAME_LENGTH = 20
    }
}
