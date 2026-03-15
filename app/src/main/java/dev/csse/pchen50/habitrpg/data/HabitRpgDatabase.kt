package dev.csse.pchen50.habitrpg.data

import androidx.room.RoomDatabase
import androidx.room.Database

@Database(
    entities = [HabitEntity::class, CompletionEntity::class, QuestRewardEntity::class],
    version = 2,
    exportSchema = true
)

abstract class HabitRpgDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun completionDao(): CompletionDao
    abstract fun questRewardDao(): QuestRewardDao
}