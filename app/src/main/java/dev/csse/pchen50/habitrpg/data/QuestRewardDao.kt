package dev.csse.pchen50.habitrpg.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestRewardDao {

    @Query("SELECT * FROM quest_rewards ORDER BY awardedAtMillis DESC")
    fun getAllQuestRewards(): Flow<List<QuestRewardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestReward(reward: QuestRewardEntity)

    @Query("DELETE FROM quest_rewards")
    suspend fun deleteAllQuestRewards()
}