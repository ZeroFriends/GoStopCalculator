package zero.friends.data.source.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import zero.friends.data.entity.GamerEntity
import zero.friends.domain.model.Target

@Dao
interface GamerDao : BaseDao<GamerEntity> {
    @Query("SELECT * FROM GamerEntity where gameId = :gameId and playerId = :playerId")
    suspend fun getAllGamer(gameId: Long, playerId: Long): List<GamerEntity>

    @Query("SELECT * FROM GamerEntity where roundId = :roundId ORDER BY CASE WHEN playerId > 0 THEN 0 ELSE 1 END, playerId ASC, id ASC")
    suspend fun getRoundGamers(roundId: Long): List<GamerEntity>

    @Query("SELECT * FROM GamerEntity where roundId = :roundId ORDER BY CASE WHEN playerId > 0 THEN 0 ELSE 1 END, playerId ASC, id ASC")
    fun observeRoundGamers(roundId: Long): Flow<List<GamerEntity>>

    @Query("DELETE FROM GamerEntity where playerId = :playerId AND roundId = :roundId")
    suspend fun deleteGamer(roundId: Long, playerId: Long)

    @Query("SELECT * FROM GamerEntity where gameId = :gameId ORDER BY roundId ASC, CASE WHEN playerId > 0 THEN 0 ELSE 1 END, playerId ASC, id ASC")
    fun observeGamers(gameId: Long): Flow<List<GamerEntity>>

    @Query("UPDATE GamerEntity SET winnerOption = :options WHERE id = :gamerId")
    suspend fun updateWinnerOption(gamerId: Long, options: String?)

    @Query("UPDATE GamerEntity SET scoreOption = :options WHERE id = :gamerId")
    suspend fun updateScoreOption(gamerId: Long, options: String?)

    @Query("UPDATE GamerEntity SET loserOption = :options WHERE id = :gamerId")
    suspend fun updateLoserOption(gamerId: Long, options: String?)

    @Query("UPDATE GamerEntity SET sellerOption = :options WHERE id = :gamerId")
    suspend fun updateSellerOption(gamerId: Long, options: String?)

    @Query("SELECT * FROM GamerEntity WHERE id = :gamerId")
    suspend fun getGamer(gamerId: Long): GamerEntity

    @Query("UPDATE GamerEntity SET account = :account WHERE id = :gamerId")
    suspend fun updateAccount(gamerId: Long, account: Int)

    @Query("SELECT * FROM GamerEntity WHERE winnerOption NOT NULL and roundId = :roundId")
    suspend fun findWinner(roundId: Long): GamerEntity

    @Query("SELECT * FROM GamerEntity WHERE sellerOption NOT NULL and roundId = :roundId")
    suspend fun findSeller(roundId: Long): GamerEntity?

    @Query("UPDATE GamerEntity SET score = :score, go = :go, shakeCount = :shakeCount, bombCount = :bombCount, nagariCount = :nagariCount WHERE id = :gamerId")
    suspend fun updateScore(gamerId: Long, score: Int, go: Int, shakeCount: Int = 0, bombCount: Int = 0, nagariCount: Int = 0)

    @Query("SELECT * FROM GamerEntity WHERE gameId = :gameId ORDER BY roundId ASC, CASE WHEN playerId > 0 THEN 0 ELSE 1 END, playerId ASC, id ASC")
    suspend fun getGamers(gameId: Long): List<GamerEntity>

    @Query("UPDATE GamerEntity SET target = :target WHERE id = :gamerId ")
    suspend fun updateTarget(gamerId: Long, target: List<Target>)
}
