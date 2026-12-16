package zero.friends.gostopcalculator.ui.board.prepare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import zero.friends.domain.model.Game
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Player
import zero.friends.domain.repository.GameRepository
import zero.friends.domain.repository.GamerRepository
import zero.friends.domain.repository.PlayerRepository
import zero.friends.domain.repository.RoundRepository
import zero.friends.domain.usecase.round.CreateNewRoundUseCase
import zero.friends.domain.usecase.round.resolveLatestActiveNagariRound

data class PrepareUiState(
    val game: Game = Game(),
    val players: List<Player> = emptyList(),
    val selectedPlayers: List<Player> = emptyList(),
    val activeNagariStreak: Int = 0,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean
        get() = selectedPlayers.size >= 2 && !isSubmitting
}

class PrepareViewModel @Inject constructor(
    @Assisted private val gameId: Long,
    private val gameRepository: GameRepository,
    private val playerRepository: PlayerRepository,
    private val createNewRound: CreateNewRoundUseCase,
    private val roundRepository: RoundRepository,
    private val gamerRepository: GamerRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PrepareUiState(game = Game(id = gameId)))
    fun uiState() = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val game = gameRepository.getGame(gameId)
                val players = playerRepository.getPlayers(gameId = game.id)
                val rounds = roundRepository.observeAllRound(game.id).firstOrNull().orEmpty()
                val allGamers = gamerRepository.observeGamers(game.id).firstOrNull().orEmpty()
                val gamersByRoundId = allGamers.groupBy { it.roundId }
                val latestNagariRound = resolveLatestActiveNagariRound(rounds, gamersByRoundId)
                val autoSelected = if (latestNagariRound != null) {
                    val prevGamers = gamersByRoundId[latestNagariRound.id].orEmpty()
                    resolveMatchingPlayers(players, prevGamers).take(4)
                } else {
                    emptyList()
                }
                val streak = latestNagariRound?.nagariStreak ?: 0
                _uiState.update { state ->
                    val resolvedSelected = if (state.selectedPlayers.isEmpty() && autoSelected.isNotEmpty()) {
                        autoSelected
                    } else {
                        state.selectedPlayers
                    }
                    state.copy(
                        game = game,
                        players = players,
                        selectedPlayers = normalizeSelectedPlayers(players, resolvedSelected),
                        activeNagariStreak = streak,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep default empty state if initial load fails cleanly instead of crashing scope.
            }
        }
    }

    private fun resolveMatchingPlayers(
        players: List<Player>,
        previousGamers: List<Gamer>,
    ): List<Player> {
        if (players.isEmpty() || previousGamers.isEmpty()) return emptyList()
        val matched = mutableListOf<Player>()
        val usedIds = mutableSetOf<Long>()
        previousGamers.forEach { gamer ->
            val found = players.firstOrNull { player ->
                player.id !in usedIds && player.id != 0L && player.id == gamer.playerId
            } ?: players.firstOrNull { player ->
                player.id !in usedIds && player.name == gamer.name
            }
            if (found != null) {
                usedIds += found.id
                matched += found
            }
        }
        return normalizeSelectedPlayers(players, matched)
    }

    fun createNewRound(
        onCreate: (gameId: Long, roundId: Long) -> Unit,
        onError: (Throwable) -> Unit = {},
    ) {
        var submittedState: PrepareUiState? = null
        _uiState.update { state ->
            if (!state.canSubmit) {
                submittedState = null
                return@update state
            }
            submittedState = state
            state.copy(isSubmitting = true)
        }
        val currentState = submittedState ?: return
        val resolvedGameId = currentState.game.id.takeIf { it != 0L } ?: gameId
        val canonicalSelectedPlayers = normalizeSelectedPlayers(
            players = currentState.players,
            selected = currentState.selectedPlayers,
        )

        viewModelScope.launch {
            try {
                val roundId = createNewRound.invoke(resolvedGameId, canonicalSelectedPlayers)
                ensureActive()
                onCreate(resolvedGameId, roundId)
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isSubmitting = false) }
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false) }
                onError(e)
            }
        }
    }

    fun onClickPlayer(check: Boolean, player: Player, overPlayerCount: () -> Unit = {}) {
        var reachedPlayerLimit = false
        _uiState.update { state ->
            reachedPlayerLimit = false
            if (state.isSubmitting) return@update state
            val alreadySelected = state.selectedPlayers.any { it.id == player.id }
            val nextSelected = if (check) {
                if (alreadySelected) {
                    return@update state
                } else if (state.selectedPlayers.size < 4) {
                    state.selectedPlayers + player
                } else {
                    reachedPlayerLimit = true
                    return@update state
                }
            } else {
                state.selectedPlayers.filterNot { it.id == player.id }
            }
            state.copy(selectedPlayers = normalizeSelectedPlayers(state.players, nextSelected))
        }
        if (reachedPlayerLimit) {
            overPlayerCount()
        }
    }

    private fun normalizeSelectedPlayers(
        players: List<Player>,
        selected: List<Player>,
    ): List<Player> {
        if (selected.isEmpty() || players.isEmpty()) return selected
        val selectedIds = selected.map { it.id }.toSet()
        val orderedFromRoster = players.filter { it.id in selectedIds }
        val rosterIds = orderedFromRoster.map { it.id }.toSet()
        val extraPlayers = selected.filter { it.id !in rosterIds }
        return orderedFromRoster + extraPlayers
    }
}
