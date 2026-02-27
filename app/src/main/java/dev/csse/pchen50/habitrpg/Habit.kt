package dev.csse.pchen50.habitrpg

enum class Frequency { EVERYDAY, WEEKENDS, WEEKLY, CUSTOM }

data class Habit(
    val id: String,
    val title: String,
    val frequency: Frequency,
    val customDays: Set<Int> = emptySet() //1=Mon ... 7=Sun
)

data class Completion(
    val id: String,
    val habitId: String,
    val habitTitle: String,
    val completedAtMillis: Long,
    val xpAwarded: Int
)