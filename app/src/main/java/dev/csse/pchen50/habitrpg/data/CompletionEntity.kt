package dev.csse.pchen50.habitrpg.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completions")
data class CompletionEntity(

    @PrimaryKey
    val id: String,

    val habitId: String,

    // Store habitTitle at time of completion
    val habitTitle: String,

    val completedAtMillis: Long,

    val xpAwarded: Int
)