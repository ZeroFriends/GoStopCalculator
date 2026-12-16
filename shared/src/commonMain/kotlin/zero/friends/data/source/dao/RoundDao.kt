package zero.friends.data.source.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import zero.friends.data.entity.RoundEntity
import zero.friends.data.entity.RoundGamers

@Dao
interface RoundDao : BaseDao<RoundEntity> {

    @Query("SELECT * FROM RoundEntity WHERE gameId = :gameId ORDER BY id ASC")
    fun observeAllRound(gameId: Long): Flow<List<RoundEntity>>

    @Query("SELECT * FROM RoundEntity")
    suspend fun getAllRounds(): List<RoundEntity>

    @Query("DELETE FROM RoundEntity WHERE id = :roundId")
    suspend fun deleteRound(roundId: Long)

    @Query("SELECT * FROM RoundEntity WHERE id = :roundId")
    suspend fun getRound(roundId: Long): RoundEntity?

    @Query("SELECT * FROM RoundEntity WHERE id = :roundId")
    fun observeRoundEntity(roundId: Long): Flow<RoundEntity?>

    @Query("UPDATE RoundEntity SET name = :name WHERE id = :roundId")
    suspend fun updateRoundName(roundId: Long, name: String)

    @Query("UPDATE RoundEntity SET isNagari = :isNagari, nagariStreak = :nagariStreak WHERE id = :roundId")
    suspend fun updateRoundNagari(roundId: Long, isNagari: Boolean, nagariStreak: Int)

    @Transaction
    @Query("SELECT * FROM RoundEntity WHERE id = :roundId")
    fun observeRoundGamers(roundId: Long): Flow<RoundGamers?>
}
