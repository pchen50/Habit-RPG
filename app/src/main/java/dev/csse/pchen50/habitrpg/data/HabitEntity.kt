package dev.csse.pchen50.habitrpg.data


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(

    @PrimaryKey
    val id: String,

    val title: String,

    // Store enum of frequency as string
    val frequency: String,

    // Store custom days as comma separated string (e.g. "1,2,3")
    val customDays: String
)