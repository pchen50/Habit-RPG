package dev.csse.pchen50.habitrpg.data

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitRpgRepository(context: Context) {

    private val databaseCallback = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
        }
    }

    private val database: HabitRpgDatabase = Room.databaseBuilder(
        context,
        HabitRpgDatabase::class.java,
        "habit_rpg.db"
    )
        .addCallback(databaseCallback)
        .fallbackToDestructiveMigration()
        .build()

    private val habitDao = database.habitDao()
    private val completionDao = database.completionDao()
    private val questRewardDao = database.questRewardDao()

    // Read functions (Flows)
    fun getHabits() = habitDao.getHabits()

    fun getHabitById(id: String) = habitDao.getHabitById(id)

    fun getAllCompletions() = completionDao.getAllCompletions()

    fun getCompletionsForHabit(habitId: String) =
        completionDao.getCompletionsForHabit(habitId)

    fun getAllQuestRewards() = questRewardDao.getAllQuestRewards()


    // Write functions
    fun addHabit(habit: HabitEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            habitDao.upsertHabit(habit)
        }
    }

    fun updateHabit(habit: HabitEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            habitDao.updateHabit(habit)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            habitDao.deleteHabit(habit)
        }
    }

    fun addCompletion(completion: CompletionEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            completionDao.insertCompletion(completion)
        }
    }

    fun deleteCompletion(completion: CompletionEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            completionDao.deleteCompletion(completion)
        }
    }

    fun clearAllHabits() {
        CoroutineScope(Dispatchers.IO).launch {
            habitDao.deleteAllHabits()
        }
    }

    fun clearAllCompletions() {
        CoroutineScope(Dispatchers.IO).launch {
            completionDao.deleteAllCompletions()
        }
    }

    fun addQuestReward(reward: QuestRewardEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            questRewardDao.insertQuestReward(reward)
        }
    }
}