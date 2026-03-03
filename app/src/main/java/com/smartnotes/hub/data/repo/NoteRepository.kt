package com.smartnotes.hub.data.repo

import androidx.room.withTransaction
import com.smartnotes.hub.data.db.SmartNotesDatabase
import com.smartnotes.hub.data.entity.NoteEntity
import com.smartnotes.hub.data.entity.NoteForumCrossRef
import com.smartnotes.hub.data.entity.NotePersonCrossRef
import com.smartnotes.hub.data.entity.NoteWithRelations
import com.smartnotes.hub.domain.ItemStatus
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.domain.NoteType
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val db: SmartNotesDatabase) {
    fun observeNotes(userId: String): Flow<List<NoteWithRelations>> = db.noteDao().observeNotesWithRelations(userId)

    suspend fun createNote(
        userId: String,
        title: String,
        description: String,
        context: NoteContext,
        type: NoteType,
        personIds: List<Long>,
        forumIds: List<Long>
    ): Long {
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val noteId = db.noteDao().insert(
                NoteEntity(
                    userId = userId,
                    title = title,
                    description = description,
                    context = context,
                    type = type,
                    createdAt = now,
                    updatedAt = now
                )
            )
            if (personIds.isNotEmpty()) {
                db.noteDao().insertPeopleRefs(personIds.map { NotePersonCrossRef(noteId, it) })
            }
            if (forumIds.isNotEmpty()) {
                db.noteDao().insertForumRefs(forumIds.map { NoteForumCrossRef(noteId, it) })
            }
            noteId
        }
    }

    suspend fun updateStatus(noteId: Long, status: ItemStatus) {
        val now = System.currentTimeMillis()
        val completedAt = if (status == ItemStatus.COMPLETED) now else null
        db.noteDao().updateStatus(noteId, status, now, completedAt)
    }

    suspend fun deleteNote(noteId: Long) {
        db.noteDao().deleteById(noteId)
    }
}
