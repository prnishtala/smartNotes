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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartnotes.hub.ui.viewmodel.ForumsViewModel

@Composable
fun ForumsScreen(
    modifier: Modifier,
    viewModel: ForumsViewModel
) {
    val forums by viewModel.forums.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Forum", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Forum name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.description,
                        onValueChange = { viewModel.description = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description") }
                    )
                    OutlinedTextField(
                        value = viewModel.recurrenceRule,
                        onValueChange = { viewModel.recurrenceRule = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Recurrence rule") },
                        singleLine = true
                    )
                    Button(onClick = { viewModel.addForum() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Add Forum")
                    }
                }
            }
        }

        if (forums.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        "No forums yet.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        items(forums, key = { it.id }) { forum ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(forum.name, style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { viewModel.deleteForum(forum.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (forum.description.isNotBlank()) Text(forum.description, style = MaterialTheme.typography.bodyLarge)
                    if (forum.recurrenceRule.isNotBlank()) Text("Recurrence: ${forum.recurrenceRule}", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

