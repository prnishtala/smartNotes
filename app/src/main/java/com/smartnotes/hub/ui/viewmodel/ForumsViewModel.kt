package com.smartnotes.hub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartnotes.hub.SessionManager
import com.smartnotes.hub.data.entity.ForumEntity
import com.smartnotes.hub.data.repo.ForumRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ForumsViewModel(
    private val sessionManager: SessionManager,
    private val forumRepository: ForumRepository
) : ViewModel() {
    private val userId = sessionManager.session.map { it.userId }

    val forums: StateFlow<List<ForumEntity>> = userId.flatMapLatest { forumRepository.observeForums(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var name by mutableStateOf("")
    var description by mutableStateOf("")
    var recurrenceRule by mutableStateOf("")

    fun addForum() {
        if (name.isBlank()) return
        viewModelScope.launch {
            forumRepository.addForum(sessionManager.session.value.userId, name.trim(), description.trim(), recurrenceRule.trim())
            name = ""
            description = ""
            recurrenceRule = ""
        }
    }

    fun deleteForum(forumId: Long) {
        viewModelScope.launch {
            forumRepository.deleteForum(forumId)
        }
    }
}
