package dev.csse.pchen50.habitrpg.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dev.csse.pchen50.habitrpg.Completion
import dev.csse.pchen50.habitrpg.Frequency
import dev.csse.pchen50.habitrpg.Habit
import java.util.UUID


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
                Habit(id = UUID.randomUUID().toString(), title = "Jogging", frequency = Frequency.EVERYDAY),
                Habit(id = UUID.randomUUID().toString(), title = "8 Hour Sleep", frequency = Frequency.EVERYDAY),
                Habit(id = UUID.randomUUID().toString(), title = "Workout", frequency = Frequency.WEEKLY),
            )
        )
        level.value = 1
        xp.value = 0
    }

    // adds, edits, and deletes task from home page
    fun addHabit(title: String, frequency: Frequency) {
        habits.add(0, Habit(UUID.randomUUID().toString(), title, frequency))
    }

    fun deleteHabit(habit: Habit) {
        habits.remove(habit)
    }

    fun editHabit(habitId: String, newTitle: String, newFrequency: Frequency) {
        val index = habits.indexOfFirst { it.id == habitId }
        if (index == -1) return
        val old = habits[index]
        habits[index] = old.copy(title = newTitle, frequency = newFrequency)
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

    // Each level increments by 300 xp
    private fun computeLevelFromXp(totalXp: Int): Int {
        return 1 + (totalXp / 300)
    }
}