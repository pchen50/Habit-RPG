package dev.csse.pchen50.habitrpg

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dev.csse.pchen50.habitrpg.ui.HabitRpgApp
import dev.csse.pchen50.habitrpg.ui.theme.HabitRPGTheme
import dev.csse.pchen50.habitrpg.workers.HabitReminderWorker
import java.util.concurrent.TimeUnit


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        // Schedule the habit reminder when the app is launched
        scheduleHabitReminder()
        enableEdgeToEdge()
        setContent {
            HabitRPGTheme {
                HabitRpgApp()
            }
        }
    }

    private fun scheduleHabitReminder() {
//        val currentTime = java.util.Calendar.getInstance()
//        val dueDate = java.util.Calendar.getInstance()
//
//        // Set target time to 8:00 PM (20:00)
//        dueDate.set(java.util.Calendar.HOUR_OF_DAY, 20)
//        dueDate.set(java.util.Calendar.MINUTE, 0)
//        dueDate.set(java.util.Calendar.SECOND, 0)
//
//        // If it's already past 8:00 PM, schedule for tomorrow
//        if (dueDate.before(currentTime)) {
//            dueDate.add(java.util.Calendar.HOUR_OF_DAY, 24)
//        }
//
//        val initialDelay = dueDate.timeInMillis - currentTime.timeInMillis
//
//        val workRequest =
//            PeriodicWorkRequestBuilder<HabitReminderWorker>(1, TimeUnit.DAYS)
//                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
//                .build()
//
//        WorkManager.getInstance(applicationContext)
//            .enqueueUniquePeriodicWork(
//                "habit_reminder",
//                ExistingPeriodicWorkPolicy.UPDATE,
//                workRequest
//            )

        // for testing, notification appears after 5 seconds
        val testWorkRequest = androidx.work.OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInitialDelay(5, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(this).enqueue(testWorkRequest)
    }

}

