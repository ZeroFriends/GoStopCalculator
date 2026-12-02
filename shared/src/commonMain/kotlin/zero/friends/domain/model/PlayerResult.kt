package zero.friends.domain.model

data class PlayerResult(
    val name: String,
    val account: Int,
    val playerId: Long = 0L,
)