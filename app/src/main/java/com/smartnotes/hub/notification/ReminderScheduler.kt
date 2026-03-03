package com.smartnotes.hub.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.smartnotes.hub.worker.RecurrenceWorker
import com.smartnotes.hub.worker.ReminderWorker
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    private val workManager: WorkManager = WorkManager.getInstance(context)

    fun scheduleReminder(followUpId: Long, title: String, remindAt: Long) {
        val delayMs = (remindAt - System.currentTimeMillis()).coerceAtLeast(0)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_FOLLOWUP_ID to followUpId,
                    ReminderWorker.KEY_TITLE to title
                )
            )
            .addTag("followup-$followUpId")
            .build()

        workManager.enqueueUniqueWork(
            "followup-reminder-$followUpId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun scheduleRecurrenceProcessing() {
        val request = PeriodicWorkRequestBuilder<RecurrenceWorker>(12, TimeUnit.HOURS).build()
        workManager.enqueueUniquePeriodicWork(
            "recurrence-engine",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelReminder(followUpId: Long) {
        workManager.cancelUniqueWork("followup-reminder-$followUpId")
    }
}
