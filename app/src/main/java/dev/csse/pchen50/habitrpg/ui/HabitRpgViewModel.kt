package dev.csse.pchen50.habitrpg.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dev.csse.pchen50.habitrpg.Completion
import dev.csse.pchen50.habitrpg.Frequency
import dev.csse.pchen50.habitrpg.Habit
import java.util.UUID
import java.time.LocalDate


class HabitRpgViewModel : ViewModel() {

    val habits = mutableStateListOf<Habit>()
    val history = mutableStateListOf<Completion>()

    var level = mutableStateOf(1)
        private set
    var xp = mutableStateOf(0)
        private set

    private val xpPerCompletion = 100

    // mock data for testing
    init {
        habits.addAll(
            listOf(
                Habit(
                    id = UUID.randomUUID().toString(),
                    title = "Jogging",
                    frequency = Frequency.CUSTOM,
                    customDays = setOf(1, 3, 5) // Mon, Wed, Fri
                ),
                Habit(id = UUID.randomUUID().toString(),
                    title = "8 Hour Sleep",
                    frequency = Frequency.EVERYDAY
                ),
                Habit(id = UUID.randomUUID().toString(),
                    title = "Workout",
                    frequency = Frequency.WEEKLY
                ),
            )
        )
        level.value = 1
        xp.value = 0
    }

    // adds, edits, and deletes task from home page
    fun addHabit(title: String, frequency: Frequency, customDays: Set<Int> = emptySet()) {
        val normalizedDays = normalizeCustomDays(frequency, customDays)
        habits.add(
            0,
            Habit(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                frequency = frequency,
                customDays = normalizedDays
            ))
    }

    fun deleteHabit(habit: Habit) {
        habits.remove(habit)
    }

    fun editHabit(habitId: String, newTitle: String, newFrequency: Frequency, newCustomDays: Set<Int> = emptySet()) {
        val index = habits.indexOfFirst { it.id == habitId }
        if (index == -1) return

        val old = habits[index]
        val normalizedDays = normalizeCustomDays(newFrequency, newCustomDays)

        habits[index] = old.copy(title = newTitle.trim(), frequency = newFrequency, customDays = normalizedDays)
    }

    // Add completion record for history page
    fun completeHabit(habit: Habit) {
        history.add(
            0,
            Completion(
                id = UUID.randomUUID().toString(),
                habitId = habit.id,
                habitTitle = habit.title,
                completedAtMillis = System.currentTimeMillis(),
                xpAwarded = xpPerCompletion
            )
        )

        // Award XP + update level
        xp.value += xpPerCompletion
        level.value = computeLevelFromXp(xp.value)
    }

    // Helper function for homescreen filtering
    fun isHabitDueToday(habit: Habit, todayIsoDay: Int = LocalDate.now().dayOfWeek.value): Boolean {
        return when (habit.frequency) {
            Frequency.EVERYDAY -> true
            Frequency.WEEKENDS -> (todayIsoDay == 6 || todayIsoDay == 7) // Sat/Sun
            Frequency.WEEKLY -> (todayIsoDay == 1) // pick Monday as "weekly day" for now
            Frequency.CUSTOM -> habit.customDays.contains(todayIsoDay)
        }
    }

    private fun normalizeCustomDays(freq: Frequency, days: Set<Int>): Set<Int> {
        if (freq != Frequency.CUSTOM) return emptySet()
        return days.filter { it in 1..7 }.toSet()
    }

    // Each level increments by 300 xp
    private fun computeLevelFromXp(totalXp: Int): Int {
        return 1 + (totalXp / 300)
    }
}