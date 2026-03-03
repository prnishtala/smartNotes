package com.smartnotes.hub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartnotes.hub.SessionManager
import com.smartnotes.hub.data.entity.NoteWithRelations
import com.smartnotes.hub.data.entity.PersonEntity
import com.smartnotes.hub.data.entity.ForumEntity
import com.smartnotes.hub.data.repo.FollowUpRepository
import com.smartnotes.hub.data.repo.ForumRepository
import com.smartnotes.hub.data.repo.NoteRepository
import com.smartnotes.hub.data.repo.PeopleRepository
import com.smartnotes.hub.domain.AssigneeType
import com.smartnotes.hub.domain.ItemStatus
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.domain.NoteType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val sessionManager: SessionManager,
    private val noteRepository: NoteRepository,
    private val peopleRepository: PeopleRepository,
    private val forumRepository: ForumRepository,
    private val followUpRepository: FollowUpRepository
) : ViewModel() {

    val session = sessionManager.session
    private val userId = session.map { it.userId }

    val notes: StateFlow<List<NoteWithRelations>> = userId.flatMapLatest { noteRepository.observeNotes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val people: StateFlow<List<PersonEntity>> = userId.flatMapLatest { peopleRepository.observePeople(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val forums: StateFlow<List<ForumEntity>> = userId.flatMapLatest { forumRepository.observeForums(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var newTitle by mutableStateOf("")
    var newDescription by mutableStateOf("")
    var newType by mutableStateOf(NoteType.DISCUSSION)
    var newContext by mutableStateOf(NoteContext.PROFESSIONAL)
    var selectedPeople by mutableStateOf(emptySet<Long>())
    var selectedForums by mutableStateOf(emptySet<Long>())

    fun syncContextWithMode() {
        newContext = session.value.mode
    }

    fun togglePerson(personId: Long) {
        selectedPeople = if (selectedPeople.contains(personId)) selectedPeople - personId else selectedPeople + personId
    }

    fun toggleForum(forumId: Long) {
        selectedForums = if (selectedForums.contains(forumId)) selectedForums - forumId else selectedForums + forumId
    }

    fun createNote() {
        val title = newTitle.trim()
        if (title.isBlank()) return

        viewModelScope.launch {
            noteRepository.createNote(
                userId = session.value.userId,
                title = title,
                description = newDescription.trim(),
                context = newContext,
                type = newType,
                personIds = selectedPeople.toList(),
                forumIds = selectedForums.toList()
            )
            newTitle = ""
            newDescription = ""
            selectedPeople = emptySet()
            selectedForums = emptySet()
            newType = NoteType.DISCUSSION
        }
    }

    fun markNoteCompleted(noteId: Long) {
        viewModelScope.launch {
            noteRepository.updateStatus(noteId, ItemStatus.COMPLETED)
        }
    }

    fun createQuickFollowUp(noteId: Long, noteTitle: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val dueAt = now + 24L * 60L * 60L * 1000L
            val remindAt = dueAt - 60L * 60L * 1000L
            followUpRepository.addFollowUp(
                userId = session.value.userId,
                noteId = noteId,
                assigneeType = AssigneeType.SELF,
                assigneePersonId = null,
                title = "Follow up: $noteTitle",
                dueAt = dueAt,
                remindAt = remindAt
            )
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            noteRepository.deleteNote(noteId)
        }
    }
}
