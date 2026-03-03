package com.smartnotes.hub.data.repo

import com.smartnotes.hub.data.dao.RecurrenceDao
import com.smartnotes.hub.data.entity.RecurrenceTemplateEntity
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.domain.NoteType
import com.smartnotes.hub.domain.RecurrenceUnit
import kotlinx.coroutines.flow.Flow

class RecurrenceRepository(private val dao: RecurrenceDao) {
    fun observeTemplates(userId: String): Flow<List<RecurrenceTemplateEntity>> = dao.observeTemplates(userId)

    suspend fun addTemplate(
        userId: String,
        title: String,
        description: String,
        context: NoteContext,
        noteType: NoteType,
        recurrenceUnit: RecurrenceUnit,
        intervalValue: Int,
        firstDueAt: Long
    ) {
        val now = System.currentTimeMillis()
        dao.insertTemplate(
            RecurrenceTemplateEntity(
                userId = userId,
                title = title,
                description = description,
                context = context,
                noteType = noteType,
                recurrenceUnit = recurrenceUnit,
                intervalValue = intervalValue.coerceAtLeast(1),
                nextDueAt = firstDueAt,
                createdAt = now,
                updatedAt = now
            )
        )
    }
}
