package dev.csse.pchen50.habitrpg.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.room.Room
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.csse.pchen50.habitrpg.R
import dev.csse.pchen50.habitrpg.data.HabitRpgDatabase
import java.util.Calendar

class HabitReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "habit_reminder_channel"
        const val NOTIFICATION_ID = 1
    }

    override suspend fun doWork(): Result {

        val database = Room.databaseBuilder(
            applicationContext,
            HabitRpgDatabase::class.java,
            "habit_rpg.db"
        ).build()

        val habitDao = database.habitDao()
        val completionDao = database.completionDao()

        val habits = habitDao.getHabitsOnce()
        val completions = completionDao.getAllCompletionsOnce()

        val today = Calendar.getInstance()

        val incompleteHabits = habits.filter { habit ->
            val completedToday = completions.any { completion ->
                completion.habitId == habit.id && isSameDay(completion.completedAtMillis)
            }
            !completedToday
        }

        if (incompleteHabits.isNotEmpty()) {
            sendNotification(incompleteHabits.size)
        }

        return Result.success()
    }

    private fun isSameDay(timeMillis: Long): Boolean {
        val cal1 = Calendar.getInstance()
        val cal2 = Calendar.getInstance()

        cal1.timeInMillis = timeMillis

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun sendNotification(count: Int) {

        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Habit Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for incomplete habits"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val message =
            if (count == 1)
                "You still have 1 habit to complete today."
            else
                "You still have $count habits to complete today."

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Habit RPG Reminder")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}