package com.smartnotes.hub.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartnotes.hub.ui.viewmodel.FollowUpsViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun FollowUpsScreen(
    modifier: Modifier,
    viewModel: FollowUpsViewModel
) {
    val followUps by viewModel.followUps.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val people by viewModel.people.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FollowUpComposer(
                viewModel = viewModel,
                noteOptions = notes.map { it.note.id to it.note.title },
                peopleOptions = people.map { it.id to it.name }
            )
        }

        if (followUps.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        "No follow-ups created yet.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        items(followUps, key = { it.id }) { followUp ->
            val noteTitle = notes.firstOrNull { it.note.id == followUp.noteId }?.note?.title ?: "Note #${followUp.noteId}"
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(followUp.title, style = MaterialTheme.typography.titleMedium)
                    Text("Note: $noteTitle", style = MaterialTheme.typography.bodyLarge)
                    Text("Due: ${DateFormat.getDateTimeInstance().format(Date(followUp.dueAt))}", style = MaterialTheme.typography.bodyLarge)
                    Text("Status: ${followUp.status}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.completeFollowUp(followUp.id) }) {
                            Text("Mark Complete")
                        }
                        TextButton(onClick = { viewModel.deleteFollowUp(followUp.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowUpComposer(
    viewModel: FollowUpsViewModel,
    noteOptions: List<Pair<Long, String>>,
    peopleOptions: List<Pair<Long, String>>
) {
    var noteMenuExpanded by remember { mutableStateOf(false) }
    var assigneeMenuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Create Follow-up", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = viewModel.title,
                onValueChange = { viewModel.title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Title") },
                singleLine = true
            )
            OutlinedTextField(
                value = viewModel.dueHours,
                onValueChange = { viewModel.dueHours = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Due in hours") },
                singleLine = true
            )

            Button(onClick = { noteMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                val selectedNoteTitle = noteOptions.firstOrNull { it.first == viewModel.selectedNoteId }?.second ?: "Select note"
                Text(selectedNoteTitle)
            }
            DropdownMenu(expanded = noteMenuExpanded, onDismissRequest = { noteMenuExpanded = false }) {
                noteOptions.forEach { (id, title) ->
                    DropdownMenuItem(
                        text = { Text(title) },
                        onClick = {
                            viewModel.selectedNoteId = id
                            noteMenuExpanded = false
                        }
                    )
                }
            }

            Button(onClick = { assigneeMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                val selectedPerson = peopleOptions.firstOrNull { it.first == viewModel.assignToPerson }?.second ?: "Assign to self"
                Text(selectedPerson)
            }
            DropdownMenu(expanded = assigneeMenuExpanded, onDismissRequest = { assigneeMenuExpanded = false }) {
                DropdownMenuItem(text = { Text("Self") }, onClick = {
                    viewModel.assignToPerson = null
                    assigneeMenuExpanded = false
                })
                peopleOptions.forEach { (id, name) ->
                    DropdownMenuItem(text = { Text(name) }, onClick = {
                        viewModel.assignToPerson = id
                        assigneeMenuExpanded = false
                    })
                }
            }

            Button(onClick = { viewModel.submitFollowUp() }, modifier = Modifier.fillMaxWidth()) {
                Text("Create Follow-up")
            }
        }
    }
}

