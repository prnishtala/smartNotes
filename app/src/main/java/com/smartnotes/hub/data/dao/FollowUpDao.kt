package com.smartnotes.hub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartnotes.hub.data.entity.FollowUpEntity
import com.smartnotes.hub.data.entity.ReminderEntity
import com.smartnotes.hub.domain.ItemStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface FollowUpDao {
    @Query("SELECT * FROM followups WHERE userId = :userId ORDER BY dueAt")
    fun observeFollowUps(userId: String): Flow<List<FollowUpEntity>>

    @Query("SELECT * FROM followups WHERE userId = :userId AND status != 'COMPLETED' AND dueAt <= :dueBefore ORDER BY dueAt")
    suspend fun getDueFollowUps(userId: String, dueBefore: Long): List<FollowUpEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(followUp: FollowUpEntity): Long

    @Update
    suspend fun update(followUp: FollowUpEntity)

    @Query("UPDATE followups SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: ItemStatus, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Query("UPDATE reminders SET state = :state, deliveredAt = :deliveredAt WHERE followUpId = :followUpId")
    suspend fun markReminder(followUpId: Long, state: String, deliveredAt: Long?)

    @Query("DELETE FROM followups WHERE id = :id")
    suspend fun deleteById(id: Long)
}
