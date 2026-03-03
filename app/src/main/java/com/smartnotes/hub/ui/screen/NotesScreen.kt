package com.smartnotes.hub.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.domain.NoteType
import com.smartnotes.hub.ui.viewmodel.NotesViewModel

@Composable
fun NotesScreen(
    modifier: Modifier,
    viewModel: NotesViewModel
) {
    val notes by viewModel.notes.collectAsState()
    val people by viewModel.people.collectAsState()
    val forums by viewModel.forums.collectAsState()
    val session by viewModel.session.collectAsState()

    LaunchedEffect(session.mode) {
        viewModel.newContext = session.mode
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NoteComposer(
                viewModel = viewModel,
                peopleLabels = people.map { it.id to it.name },
                forumLabels = forums.map { it.id to it.name }
            )
        }

        if (notes.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        "No notes yet. Add your first note from the composer above.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        items(notes, key = { it.note.id }) { note ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(note.note.title, style = MaterialTheme.typography.titleLarge)
                    if (note.note.description.isNotBlank()) {
                        Text(note.note.description, style = MaterialTheme.typography.bodyLarge)
                    }
                    Text(
                        "${note.note.context} • ${note.note.type} • ${note.note.status}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (note.people.isNotEmpty()) {
                        Text("People: ${note.people.joinToString { it.name }}", style = MaterialTheme.typography.bodyLarge)
                    }
                    if (note.forums.isNotEmpty()) {
                        Text("Forums: ${note.forums.joinToString { it.name }}", style = MaterialTheme.typography.bodyLarge)
                    }
                    Text("Follow-ups: ${note.followUps.size}", style = MaterialTheme.typography.bodyLarge)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { viewModel.createQuickFollowUp(note.note.id, note.note.title) }) {
                            Text("Quick Follow-up")
                        }
                        OutlinedButton(onClick = { viewModel.markNoteCompleted(note.note.id) }) {
                            Text("Complete")
                        }
                    }
                    TextButton(onClick = { viewModel.deleteNote(note.note.id) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteComposer(
    viewModel: NotesViewModel,
    peopleLabels: List<Pair<Long, String>>,
    forumLabels: List<Pair<Long, String>>
) {
    var typeMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Create Note", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = viewModel.newTitle,
                onValueChange = { viewModel.newTitle = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Title") },
                singleLine = true
            )
            OutlinedTextField(
                value = viewModel.newDescription,
                onValueChange = { viewModel.newDescription = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = viewModel.newContext == NoteContext.PROFESSIONAL,
                    onClick = { viewModel.newContext = NoteContext.PROFESSIONAL },
                    label = { Text("Professional") }
                )
                FilterChip(
                    selected = viewModel.newContext == NoteContext.PERSONAL,
                    onClick = { viewModel.newContext = NoteContext.PERSONAL },
                    label = { Text("Personal") }
                )
            }

            Button(onClick = { typeMenuExpanded = true }) {
                Text("Type: ${viewModel.newType.name}")
            }
            DropdownMenu(expanded = typeMenuExpanded, onDismissRequest = { typeMenuExpanded = false }) {
                NoteType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.name) },
                        onClick = {
                            viewModel.newType = type
                            typeMenuExpanded = false
                        }
                    )
                }
            }

            if (peopleLabels.isNotEmpty()) {
                Text("Tag People", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(peopleLabels) { (id, label) ->
                        FilterChip(
                            selected = viewModel.selectedPeople.contains(id),
                            onClick = { viewModel.togglePerson(id) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (forumLabels.isNotEmpty()) {
                Text("Tag Forums", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(forumLabels) { (id, label) ->
                        FilterChip(
                            selected = viewModel.selectedForums.contains(id),
                            onClick = { viewModel.toggleForum(id) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Button(onClick = { viewModel.createNote() }, modifier = Modifier.fillMaxWidth()) {
                Text("Save Note")
            }
        }
    }
}
