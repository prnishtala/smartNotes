package com.smartnotes.hub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartnotes.hub.SessionManager
import com.smartnotes.hub.data.entity.FollowUpEntity
import com.smartnotes.hub.data.entity.NoteWithRelations
import com.smartnotes.hub.data.entity.PersonEntity
import com.smartnotes.hub.data.repo.FollowUpRepository
import com.smartnotes.hub.data.repo.NoteRepository
import com.smartnotes.hub.data.repo.PeopleRepository
import com.smartnotes.hub.domain.AssigneeType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FollowUpsViewModel(
    private val sessionManager: SessionManager,
    private val noteRepository: NoteRepository,
    private val peopleRepository: PeopleRepository,
    private val followUpRepository: FollowUpRepository
) : ViewModel() {
    private val userId = sessionManager.session.map { it.userId }

    val notes: StateFlow<List<NoteWithRelations>> = userId.flatMapLatest { noteRepository.observeNotes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val people: StateFlow<List<PersonEntity>> = userId.flatMapLatest { peopleRepository.observePeople(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val followUps: StateFlow<List<FollowUpEntity>> = userId.flatMapLatest { followUpRepository.observeFollowUps(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var title by mutableStateOf("")
    var selectedNoteId by mutableStateOf<Long?>(null)
    var dueHours by mutableStateOf("24")
    var assignToPerson by mutableStateOf<Long?>(null)

    fun submitFollowUp() {
        val noteId = selectedNoteId ?: return
        val parsedHours = dueHours.toLongOrNull()?.coerceAtLeast(1) ?: 24L
        val followUpTitle = title.trim().ifBlank { "Follow-up" }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val dueAt = now + parsedHours * 60L * 60L * 1000L
            val remindAt = dueAt - 60L * 60L * 1000L
            val assignee = assignToPerson
            followUpRepository.addFollowUp(
                userId = sessionManager.session.value.userId,
                noteId = noteId,
                assigneeType = if (assignee == null) AssigneeType.SELF else AssigneeType.PERSON,
                assigneePersonId = assignee,
                title = followUpTitle,
                dueAt = dueAt,
                remindAt = remindAt
            )
            title = ""
            dueHours = "24"
            assignToPerson = null
        }
    }

    fun completeFollowUp(id: Long) {
        viewModelScope.launch { followUpRepository.completeFollowUp(id) }
    }

    fun deleteFollowUp(id: Long) {
        viewModelScope.launch { followUpRepository.deleteFollowUp(id) }
    }
}
