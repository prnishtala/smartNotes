package com.smartnotes.hub.data.repo

import com.smartnotes.hub.data.dao.ForumDao
import com.smartnotes.hub.data.entity.ForumEntity
import kotlinx.coroutines.flow.Flow

class ForumRepository(private val dao: ForumDao) {
    fun observeForums(userId: String): Flow<List<ForumEntity>> = dao.observeForums(userId)

    suspend fun addForum(userId: String, name: String, description: String, recurrenceRule: String) {
        dao.insert(
            ForumEntity(
                userId = userId,
                name = name,
                description = description,
                recurrenceRule = recurrenceRule,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteForum(forumId: Long) {
        dao.deleteById(forumId)
    }
}
