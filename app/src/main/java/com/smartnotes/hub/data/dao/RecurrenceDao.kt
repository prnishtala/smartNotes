package com.smartnotes.hub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartnotes.hub.data.entity.RecurrenceInstanceEntity
import com.smartnotes.hub.data.entity.RecurrenceTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurrenceDao {
    @Query("SELECT * FROM recurrence_templates WHERE userId = :userId ORDER BY nextDueAt")
    fun observeTemplates(userId: String): Flow<List<RecurrenceTemplateEntity>>

    @Query("SELECT * FROM recurrence_templates WHERE isActive = 1 AND nextDueAt <= :now")
    suspend fun getTemplatesDue(now: Long): List<RecurrenceTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: RecurrenceTemplateEntity): Long

    @Update
    suspend fun updateTemplate(template: RecurrenceTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstance(instance: RecurrenceInstanceEntity): Long
}
