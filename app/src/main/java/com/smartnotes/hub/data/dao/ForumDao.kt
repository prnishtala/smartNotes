package com.smartnotes.hub.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartnotes.hub.data.entity.ForumEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ForumDao {
    @Query("SELECT * FROM forums WHERE userId = :userId ORDER BY name")
    fun observeForums(userId: String): Flow<List<ForumEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(forum: ForumEntity): Long

    @Update
    suspend fun update(forum: ForumEntity)

    @Delete
    suspend fun delete(forum: ForumEntity)

    @Query("DELETE FROM forums WHERE id = :forumId")
    suspend fun deleteById(forumId: Long)
}
