package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.UserPreferencesDataStore
import com.example.data.repository.SproutStepRepository
import com.example.widget.SproutWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MidnightResetWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val appContext = applicationContext
        val repo = SproutStepRepository.getInstance(appContext) {
            SproutWidgetUpdater.refreshAll(appContext)
        }
        repo.ensureSeeded()
        repo.syncDailyResetIfNeeded()
        SproutWidgetUpdater.refreshAll(appContext)
        MidnightResetScheduler.scheduleNextMidnight(appContext, replaceExisting = true)
        return Result.success()
    }
}

class MidnightResetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SproutStepRepository.getInstance(appContext) {
                    SproutWidgetUpdater.refreshAll(appContext)
                }
                repo.ensureSeeded()
                repo.syncDailyResetIfNeeded()
                SproutWidgetUpdater.refreshAll(appContext)
                MidnightResetScheduler.scheduleNextMidnight(appContext, replaceExisting = true)
                val prefs = UserPreferencesDataStore(appContext).getPreferencesOnce()
                if (prefs.remindersEnabled) {
                    ReminderScheduler.schedule(appContext, prefs.reminderWindow)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

object MidnightResetScheduler {
    private const val UNIQUE_WORK_NAME = "sproutstep_midnight_reset_work"
    private const val ALARM_REQUEST_CODE = 4202

    fun millisUntilNextMidnight(now: Calendar = Calendar.getInstance()): Long {
        val nextMidnight = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 2)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextMidnight.timeInMillis - now.timeInMillis).coerceAtLeast(1_000L)
    }

    fun scheduleNextMidnight(context: Context, replaceExisting: Boolean = false) {
        val appContext = context.applicationContext
        val now = Calendar.getInstance()
        val delayMillis = millisUntilNextMidnight(now)

        val workRequest = OneTimeWorkRequestBuilder<MidnightResetWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(appContext).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            if (replaceExisting) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            workRequest
        )

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager != null) {
            val intent = Intent(appContext, MidnightResetReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerAt = now.timeInMillis + delayMillis
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }
}
