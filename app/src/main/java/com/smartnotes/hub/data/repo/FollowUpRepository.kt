package com.smartnotes.hub.data.repo

import com.smartnotes.hub.data.dao.FollowUpDao
import com.smartnotes.hub.data.entity.FollowUpEntity
import com.smartnotes.hub.data.entity.ReminderEntity
import com.smartnotes.hub.domain.AssigneeType
import com.smartnotes.hub.domain.ItemStatus
import com.smartnotes.hub.notification.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class FollowUpRepository(
    private val dao: FollowUpDao,
    private val reminderScheduler: ReminderScheduler
) {
    fun observeFollowUps(userId: String): Flow<List<FollowUpEntity>> = dao.observeFollowUps(userId)

    suspend fun addFollowUp(
        userId: String,
        noteId: Long,
        assigneeType: AssigneeType,
        assigneePersonId: Long?,
        title: String,
        dueAt: Long,
        remindAt: Long
    ) {
        val now = System.currentTimeMillis()
        val followUpId = dao.insert(
            FollowUpEntity(
                userId = userId,
                noteId = noteId,
                assigneeType = assigneeType,
                assigneePersonId = assigneePersonId,
                title = title,
                dueAt = dueAt,
                remindAt = remindAt,
                createdAt = now,
                updatedAt = now
            )
        )

        dao.insertReminder(
            ReminderEntity(
                followUpId = followUpId,
                triggerAt = remindAt
            )
        )

        reminderScheduler.scheduleReminder(followUpId, title, remindAt)
    }

    suspend fun completeFollowUp(id: Long) {
        dao.updateStatus(id, ItemStatus.COMPLETED, System.currentTimeMillis())
    }

    suspend fun markReminderDelivered(followUpId: Long) {
        dao.markReminder(followUpId, "delivered", System.currentTimeMillis())
    }

    suspend fun deleteFollowUp(id: Long) {
        reminderScheduler.cancelReminder(id)
        dao.deleteById(id)
    }
}
