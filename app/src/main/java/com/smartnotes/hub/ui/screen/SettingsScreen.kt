package com.smartnotes.hub.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.smartnotes.hub.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier,
    viewModel: SettingsViewModel
) {
    val session by viewModel.session.collectAsState()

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
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Account", style = MaterialTheme.typography.titleLarge)
                    Text("User: ${session.userId}", style = MaterialTheme.typography.bodyLarge)
                    Text("Mode: ${session.mode}", style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = { viewModel.toggleMode() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Toggle Mode")
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Backup", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = { viewModel.createBackupStub() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Create Local Backup")
                    }
                    Button(onClick = { viewModel.checkBackup() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Check Backup")
                    }
                    Text(viewModel.lastBackupMessage, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recurring Template", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = viewModel.recurrenceTitle,
                        onValueChange = { viewModel.recurrenceTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = viewModel.recurrenceDescription,
                        onValueChange = { viewModel.recurrenceDescription = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description") }
                    )
                    Button(onClick = { viewModel.addMonthlyRecurringTemplate() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Add Monthly Template")
                    }
                }
            }
        }

        item {
            TextButton(onClick = { viewModel.signOut() }, modifier = Modifier.fillMaxWidth()) {
                Text("Sign Out", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
