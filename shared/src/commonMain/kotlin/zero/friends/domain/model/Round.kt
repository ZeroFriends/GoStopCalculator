package zero.friends.domain.model

data class Round(
    val id: Long,
//    val gamers: List<Gamer>,
    val gameId: Long,
    val name: String = "",
    val isNagari: Boolean = false,
    val nagariStreak: Int = 0,
)