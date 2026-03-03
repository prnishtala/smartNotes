package com.smartnotes.hub.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartnotes.hub.SmartNotesApp
import com.smartnotes.hub.data.entity.NoteEntity
import com.smartnotes.hub.data.entity.RecurrenceInstanceEntity
import java.util.Calendar

class RecurrenceWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as SmartNotesApp
        val db = app.container.database
        val now = System.currentTimeMillis()
        val dueTemplates = db.recurrenceDao().getTemplatesDue(now)

        dueTemplates.forEach { template ->
            val noteId = db.noteDao().insert(
                NoteEntity(
                    userId = template.userId,
                    title = template.title,
                    description = template.description,
                    context = template.context,
                    type = template.noteType,
                    createdAt = now,
                    updatedAt = now
                )
            )

            db.recurrenceDao().insertInstance(
                RecurrenceInstanceEntity(
                    templateId = template.id,
                    noteId = noteId,
                    dueAt = template.nextDueAt,
                    createdAt = now
                )
            )

            val nextDue = computeNextDue(template.nextDueAt, template.recurrenceUnit.name, template.intervalValue)
            db.recurrenceDao().updateTemplate(
                template.copy(nextDueAt = nextDue, updatedAt = now)
            )
        }

        return Result.success()
    }

    private fun computeNextDue(currentDue: Long, unit: String, intervalValue: Int): Long {
        val calendar = Calendar.getInstance().apply { timeInMillis = currentDue }
        when (unit) {
            "MONTHLY" -> calendar.add(Calendar.MONTH, intervalValue.coerceAtLeast(1))
            "YEARLY" -> calendar.add(Calendar.YEAR, intervalValue.coerceAtLeast(1))
            else -> calendar.add(Calendar.DAY_OF_YEAR, intervalValue.coerceAtLeast(1))
        }
        return calendar.timeInMillis
    }
}
