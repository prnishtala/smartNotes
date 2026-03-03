package com.smartnotes.hub.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.smartnotes.hub.data.entity.NoteEntity
import com.smartnotes.hub.data.entity.NoteForumCrossRef
import com.smartnotes.hub.data.entity.NotePersonCrossRef
import com.smartnotes.hub.data.entity.NoteWithRelations
import com.smartnotes.hub.domain.ItemStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Transaction
    @Query("SELECT * FROM notes WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeNotesWithRelations(userId: String): Flow<List<NoteWithRelations>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteById(noteId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeopleRefs(refs: List<NotePersonCrossRef>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForumRefs(refs: List<NoteForumCrossRef>)

    @Query("DELETE FROM note_people WHERE noteId = :noteId")
    suspend fun clearPeopleRefs(noteId: Long)

    @Query("DELETE FROM note_forums WHERE noteId = :noteId")
    suspend fun clearForumRefs(noteId: Long)

    @Query("UPDATE notes SET status = :status, updatedAt = :updatedAt, completedAt = :completedAt WHERE id = :noteId")
    suspend fun updateStatus(noteId: Long, status: ItemStatus, updatedAt: Long, completedAt: Long?)
}
