package com.smartnotes.hub.data.repo

import com.smartnotes.hub.data.dao.PeopleDao
import com.smartnotes.hub.data.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

class PeopleRepository(private val dao: PeopleDao) {
    fun observePeople(userId: String): Flow<List<PersonEntity>> = dao.observePeople(userId)

    suspend fun addPerson(userId: String, name: String, role: String, contact: String) {
        dao.insert(
            PersonEntity(
                userId = userId,
                name = name,
                role = role,
                contact = contact,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePerson(personId: Long) {
        dao.deleteById(personId)
    }
}
