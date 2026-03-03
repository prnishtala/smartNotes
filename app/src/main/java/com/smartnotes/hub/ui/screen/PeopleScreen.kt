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
import com.smartnotes.hub.ui.viewmodel.PeopleViewModel

@Composable
fun PeopleScreen(
    modifier: Modifier,
    viewModel: PeopleViewModel
) {
    val people by viewModel.people.collectAsState()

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
                    Text("Add Person", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.role,
                        onValueChange = { viewModel.role = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Role") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.contact,
                        onValueChange = { viewModel.contact = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Contact") },
                        singleLine = true
                    )
                    Button(onClick = { viewModel.addPerson() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Add Person")
                    }
                }
            }
        }

        if (people.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Text(
                        "No people added yet.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        items(people, key = { it.id }) { person ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(person.name, style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { viewModel.deletePerson(person.id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (person.role.isNotBlank()) Text(person.role, style = MaterialTheme.typography.bodyLarge)
                    if (person.contact.isNotBlank()) Text(person.contact, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

