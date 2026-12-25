package dev.sqdev.habittracker

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun claim(claim: QuestClaim)

    @Query("SELECT * FROM quest_claims WHERE date = :date")
    fun claimsFor(date: String): Flow<List<QuestClaim>>

    @Query("SELECT COALESCE(SUM(coins), 0) FROM quest_claims")
    fun totalEarned(): Flow<Int>
}