package dev.sqdev.habittracker

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// One row per task: how many times it was logged in a month
data class CategoryCount(val categoryId: Long, val taskCount: Int)

// The most recent date each task was logged
data class CategoryLastDate(val categoryId: Long, val lastDate: String)

@Dao
interface ProductivityEntryDao {
    @Insert
    suspend fun insert(entry: ProductivityEntry): Long

    @Update
    suspend fun update(entry: ProductivityEntry)

    @Delete
    suspend fun delete(entry: ProductivityEntry)

    @Query("SELECT * FROM productivity_entries ORDER BY date DESC, time DESC")
    fun getAllEntries(): Flow<List<ProductivityEntry>>

    @Query("SELECT COUNT(*) FROM productivity_entries WHERE categoryId = :categoryId")
    suspend fun countByCategory(categoryId: Long): Int

    // monthPrefix looks like "2026-12" (dates are stored as yyyy-MM-dd)
    @Query("SELECT categoryId, COUNT(*) AS taskCount FROM productivity_entries WHERE date LIKE :monthPrefix || '%' GROUP BY categoryId")
    suspend fun countsByCategoryForMonth(monthPrefix: String): List<CategoryCount>

    // Every date (yyyy-MM-dd) with at least one logged task; used by the evening reminder
    @Query("SELECT DISTINCT date FROM productivity_entries")
    suspend fun getLoggedDates(): List<String>

    // Used by the chore reminder to find chores that haven't been done lately
    @Query("SELECT categoryId, MAX(date) AS lastDate FROM productivity_entries GROUP BY categoryId")
    suspend fun lastLoggedPerCategory(): List<CategoryLastDate>
}