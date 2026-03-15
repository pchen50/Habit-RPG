package dev.csse.pchen50.habitrpg.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quest_rewards")
data class QuestRewardEntity(
    @PrimaryKey
    val id: String,
    val questType: String,          // "daily" or "weekly"
    val awardedAtMillis: Long,
    val xpAwarded: Int
)