package dev.csse.pchen50.habitrpg.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {

    // default order to be most recent first
    @Query("SELECT * FROM completions ORDER BY completedAtMillis DESC")
    fun getAllCompletions(): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY completedAtMillis DESC")
    fun getCompletionsForHabit(habitId: String): Flow<List<CompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: CompletionEntity)

    @Delete
    suspend fun deleteCompletion(completion: CompletionEntity)

    @Query("DELETE FROM completions")
    suspend fun deleteAllCompletions()

    @Query("SELECT * FROM completions")
    suspend fun getAllCompletionsOnce(): List<CompletionEntity>
}