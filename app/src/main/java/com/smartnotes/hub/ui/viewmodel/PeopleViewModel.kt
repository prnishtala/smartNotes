package com.smartnotes.hub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartnotes.hub.SessionManager
import com.smartnotes.hub.data.entity.PersonEntity
import com.smartnotes.hub.data.repo.PeopleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PeopleViewModel(
    private val sessionManager: SessionManager,
    private val peopleRepository: PeopleRepository
) : ViewModel() {
    private val userId = sessionManager.session.map { it.userId }

    val people: StateFlow<List<PersonEntity>> = userId.flatMapLatest { peopleRepository.observePeople(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var name by mutableStateOf("")
    var role by mutableStateOf("")
    var contact by mutableStateOf("")

    fun addPerson() {
        if (name.isBlank()) return
        viewModelScope.launch {
            peopleRepository.addPerson(sessionManager.session.value.userId, name.trim(), role.trim(), contact.trim())
            name = ""
            role = ""
            contact = ""
        }
    }

    fun deletePerson(personId: Long) {
        viewModelScope.launch {
            peopleRepository.deletePerson(personId)
        }
    }
}
