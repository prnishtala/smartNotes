package com.smartnotes.hub.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartnotes.hub.SmartNotesApp
import com.smartnotes.hub.notification.NotificationHelper

class ReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val followUpId = inputData.getLong(KEY_FOLLOWUP_ID, -1)
        val title = inputData.getString(KEY_TITLE).orEmpty().ifBlank { "Follow-up due" }
        if (followUpId <= 0) return Result.failure()

        NotificationHelper.showFollowUpNotification(
            context = applicationContext,
            notificationId = followUpId.toInt(),
            title = "Smart Notes Hub",
            body = title
        )

        val app = applicationContext as SmartNotesApp
        app.container.followUpRepository.markReminderDelivered(followUpId)
        return Result.success()
    }

    companion object {
        const val KEY_FOLLOWUP_ID = "followup_id"
        const val KEY_TITLE = "title"
    }
}
