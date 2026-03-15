package dev.csse.pchen50.habitrpg.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.csse.pchen50.habitrpg.Completion
import dev.csse.pchen50.habitrpg.Frequency
import dev.csse.pchen50.habitrpg.Habit
import dev.csse.pchen50.habitrpg.data.CompletionEntity
import dev.csse.pchen50.habitrpg.data.HabitEntity
import dev.csse.pchen50.habitrpg.data.HabitRpgRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import dev.csse.pchen50.habitrpg.data.QuestRewardEntity

class HabitRpgViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HabitRpgRepository(application.applicationContext)

    val habits = mutableStateListOf<Habit>()
    val history = mutableStateListOf<Completion>()
    val questRewards = mutableStateListOf<QuestRewardEntity>()

    var level = mutableStateOf(1)
        private set

    var xp = mutableStateOf(0)
        private set

    init {
        observeHabits()
        observeHistory()
        observeQuestRewards()
    }

    private fun observeHabits() {
        viewModelScope.launch {
            repository.getHabits().collectLatest { habitEntities ->
                habits.clear()
                habits.addAll(habitEntities.map { it.toHabit() })
            }
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            repository.getAllCompletions().collectLatest { completionEntities ->
                history.clear()
                history.addAll(completionEntities.map { it.toCompletion() })
                recalculateXpAndLevel()
            }
        }
    }

    private fun observeQuestRewards() {
        viewModelScope.launch {
            repository.getAllQuestRewards().collectLatest { rewards ->
                questRewards.clear()
                questRewards.addAll(rewards)
                recalculateXpAndLevel()
            }
        }
    }


    // CRUD for habits
    fun addHabit(
        title: String,
        frequency: Frequency,
        customDays: Set<Int> = emptySet()
    ) {
        val normalizedDays = normalizeCustomDays(frequency, customDays)

        val entity = HabitEntity(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            frequency = frequency.name,
            customDays = customDaysToString(normalizedDays)
        )

        repository.addHabit(entity)
    }

    fun deleteHabit(habit: Habit) {
        repository.deleteHabit(habit.toEntity())
    }

    fun editHabit(
        habitId: String,
        newTitle: String,
        newFrequency: Frequency,
        newCustomDays: Set<Int> = emptySet()
    ) {
        val normalizedDays = normalizeCustomDays(newFrequency, newCustomDays)

        val updated = HabitEntity(
            id = habitId,
            title = newTitle.trim(),
            frequency = newFrequency.name,
            customDays = customDaysToString(normalizedDays)
        )

        repository.updateHabit(updated)
    }


    // Completion / history
    fun completeHabit(habit: Habit) {
        if (isHabitCompletedToday(habit.id)) return

        val completionTime = System.currentTimeMillis()

        val completion = CompletionEntity(
            id = UUID.randomUUID().toString(),
            habitId = habit.id,
            habitTitle = habit.title,
            completedAtMillis = completionTime,
            xpAwarded = 100
        )

        repository.addCompletion(completion)

        awardDailyQuestIfNeeded()

        val weeklyCountIncludingThisCompletion = getWeeklyCompletionCount() + 1
        awardWeeklyQuestIfNeeded(weeklyCountIncludingThisCompletion)
    }


    // Helper function for HomeScreen filtering
    fun isHabitDueToday(
        habit: Habit,
        todayIsoDay: Int = getTodayIsoDay()
    ): Boolean {
        return when (habit.frequency) {
            Frequency.EVERYDAY -> true
            Frequency.WEEKENDS -> (todayIsoDay == 6 || todayIsoDay == 7)
            Frequency.WEEKLY -> (todayIsoDay == 1) // Monday for now
            Frequency.CUSTOM -> habit.customDays.contains(todayIsoDay)
        }
    }

    // Mapping helpers
    private fun HabitEntity.toHabit(): Habit {
        return Habit(
            id = id,
            title = title,
            frequency = Frequency.valueOf(frequency),
            customDays = stringToCustomDays(customDays)
        )
    }

    private fun CompletionEntity.toCompletion(): Completion {
        return Completion(
            id = id,
            habitId = habitId,
            habitTitle = habitTitle,
            completedAtMillis = completedAtMillis,
            xpAwarded = xpAwarded
        )
    }

    private fun Habit.toEntity(): HabitEntity {
        return HabitEntity(
            id = id,
            title = title,
            frequency = frequency.name,
            customDays = customDaysToString(customDays)
        )
    }

    private fun customDaysToString(days: Set<Int>): String {
        return days.sorted().joinToString(",")
    }

    private fun stringToCustomDays(days: String): Set<Int> {
        if (days.isBlank()) return emptySet()

        return days
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()
    }

    private fun normalizeCustomDays(freq: Frequency, days: Set<Int>): Set<Int> {
        if (freq != Frequency.CUSTOM) return emptySet()
        return days.filter { it in 1..7 }.toSet()
    }

    private fun getTodayIsoDay(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isSameWeekSundayReset(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply {
            timeInMillis = time1
            firstDayOfWeek = Calendar.SUNDAY
        }
        val cal2 = Calendar.getInstance().apply {
            timeInMillis = time2
            firstDayOfWeek = Calendar.SUNDAY
        }

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.WEEK_OF_YEAR) == cal2.get(Calendar.WEEK_OF_YEAR)
    }

    fun hasClaimedDailyQuestToday(): Boolean {
        val now = System.currentTimeMillis()
        return questRewards.any {
            it.questType == "DAILY" && isSameDay(it.awardedAtMillis, now)
        }
    }

    fun hasClaimedWeeklyQuestThisWeek(): Boolean {
        val now = System.currentTimeMillis()
        return questRewards.any {
            it.questType == "WEEKLY" && isSameWeekSundayReset(it.awardedAtMillis, now)
        }
    }

    private fun awardDailyQuestIfNeeded() {
        if (!hasClaimedDailyQuestToday()) {
            repository.addQuestReward(
                QuestRewardEntity(
                    id = UUID.randomUUID().toString(),
                    questType = "DAILY",
                    awardedAtMillis = System.currentTimeMillis(),
                    xpAwarded = 300
                )
            )
        }
    }

    private fun awardWeeklyQuestIfNeeded(currentWeekCompletionCount: Int) {
        if (currentWeekCompletionCount >= 7 && !hasClaimedWeeklyQuestThisWeek()) {
            repository.addQuestReward(
                QuestRewardEntity(
                    id = UUID.randomUUID().toString(),
                    questType = "WEEKLY",
                    awardedAtMillis = System.currentTimeMillis(),
                    xpAwarded = 700
                )
            )
        }
    }

    private fun xpNeededForLevel(level: Int): Int {
        return 200 + (level * 100)
    }

    private fun computeLevelFromXp(totalXp: Int): Int {
        var level = 1
        var remainingXp = totalXp

        while (remainingXp >= xpNeededForLevel(level)) {
            remainingXp -= xpNeededForLevel(level)
            level++
        }

        return level
    }

    fun getXpIntoCurrentLevel(): Int {
        var currentLevel = 1
        var remainingXp = xp.value

        while (remainingXp >= xpNeededForLevel(currentLevel)) {
            remainingXp -= xpNeededForLevel(currentLevel)
            currentLevel++
        }

        return remainingXp
    }

    fun getXpNeededForNextLevel(): Int {
        return xpNeededForLevel(level.value)
    }

    private fun recalculateXpAndLevel() {
        val completionXp = history.sumOf { it.xpAwarded }
        val rewardXp = questRewards.sumOf { it.xpAwarded }
        val totalXp = completionXp + rewardXp

        xp.value = totalXp
        level.value = computeLevelFromXp(totalXp)
    }

    fun getWeeklyCompletionCount(): Int {
        val now = System.currentTimeMillis()
        return history.count { completion ->
            isSameWeekSundayReset(completion.completedAtMillis, now)
        }
    }

    fun isHabitCompletedToday(habitId: String): Boolean {
        val now = System.currentTimeMillis()
        return history.any { completion ->
            completion.habitId == habitId && isSameDay(completion.completedAtMillis, now)
        }
    }

    fun getTodayCompletedHabits(): List<Completion> {
        val now = System.currentTimeMillis()

        return history
            .filter { completion ->
                isSameDay(completion.completedAtMillis, now)
            }
            // if somehow completed more than once in the same day,
            // only show it once on Home
            .distinctBy { it.habitId }
    }
}