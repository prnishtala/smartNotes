package com.smartnotes.hub.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotes.hub.AppContainer
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.ui.screen.AuthScreen
import com.smartnotes.hub.ui.screen.ForumsScreen
import com.smartnotes.hub.ui.screen.FollowUpsScreen
import com.smartnotes.hub.ui.screen.NotesScreen
import com.smartnotes.hub.ui.screen.PeopleScreen
import com.smartnotes.hub.ui.screen.SettingsScreen
import com.smartnotes.hub.ui.viewmodel.AuthViewModel
import com.smartnotes.hub.ui.viewmodel.ForumsViewModel
import com.smartnotes.hub.ui.viewmodel.FollowUpsViewModel
import com.smartnotes.hub.ui.viewmodel.NotesViewModel
import com.smartnotes.hub.ui.viewmodel.PeopleViewModel
import com.smartnotes.hub.ui.viewmodel.SettingsViewModel

private enum class Tab(val label: String, val icon: ImageVector) {
    NOTES("Notes", Icons.Filled.Description),
    PEOPLE("People", Icons.Filled.People),
    FORUMS("Forums", Icons.Filled.Groups),
    FOLLOW_UPS("Follow-ups", Icons.Filled.NotificationsActive),
    SETTINGS("Settings", Icons.Filled.Settings)
}

@Composable
fun SmartNotesRoot(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(factory = simpleFactory { AuthViewModel(container.sessionManager) })
    val session by authViewModel.session.collectAsState()

    if (!session.isAuthenticated) {
        AuthScreen(
            onGoogleSignIn = authViewModel::signInGoogle,
            onOtpSignIn = authViewModel::signInOtp
        )
        return
    }

    val notesViewModel: NotesViewModel = viewModel(factory = simpleFactory {
        NotesViewModel(
            sessionManager = container.sessionManager,
            noteRepository = container.noteRepository,
            peopleRepository = container.peopleRepository,
            forumRepository = container.forumRepository,
            followUpRepository = container.followUpRepository
        )
    })

    val peopleViewModel: PeopleViewModel = viewModel(factory = simpleFactory {
        PeopleViewModel(container.sessionManager, container.peopleRepository)
    })

    val forumsViewModel: ForumsViewModel = viewModel(factory = simpleFactory {
        ForumsViewModel(container.sessionManager, container.forumRepository)
    })

    val followUpsViewModel: FollowUpsViewModel = viewModel(factory = simpleFactory {
        FollowUpsViewModel(
            sessionManager = container.sessionManager,
            noteRepository = container.noteRepository,
            peopleRepository = container.peopleRepository,
            followUpRepository = container.followUpRepository
        )
    })

    val settingsViewModel: SettingsViewModel = viewModel(factory = simpleFactory {
        SettingsViewModel(
            sessionManager = container.sessionManager,
            backupRepository = container.backupRepository,
            recurrenceRepository = container.recurrenceRepository
        )
    })

    SmartNotesHome(
        mode = session.mode,
        notesViewModel = notesViewModel,
        peopleViewModel = peopleViewModel,
        forumsViewModel = forumsViewModel,
        followUpsViewModel = followUpsViewModel,
        settingsViewModel = settingsViewModel
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartNotesHome(
    mode: NoteContext,
    notesViewModel: NotesViewModel,
    peopleViewModel: PeopleViewModel,
    forumsViewModel: ForumsViewModel,
    followUpsViewModel: FollowUpsViewModel,
    settingsViewModel: SettingsViewModel
) {
    var currentTab by remember { mutableStateOf(Tab.NOTES) }
    val colors = androidx.compose.material3.MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.surfaceVariant,
                        colors.background
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Smart Notes Hub", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = {
                                    Text(
                                        if (mode == NoteContext.PROFESSIONAL) "Professional Mode" else "Personal Mode",
                                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge
                                    )
                                }
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = colors.surfaceColorAtElevation(2.dp),
                    tonalElevation = 6.dp
                ) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            val contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 4.dp,
                start = 0.dp,
                end = 0.dp
            )
            when (currentTab) {
                Tab.NOTES -> NotesScreen(modifier = Modifier.padding(contentPadding), viewModel = notesViewModel)
                Tab.PEOPLE -> PeopleScreen(modifier = Modifier.padding(contentPadding), viewModel = peopleViewModel)
                Tab.FORUMS -> ForumsScreen(modifier = Modifier.padding(contentPadding), viewModel = forumsViewModel)
                Tab.FOLLOW_UPS -> FollowUpsScreen(modifier = Modifier.padding(contentPadding), viewModel = followUpsViewModel)
                Tab.SETTINGS -> SettingsScreen(modifier = Modifier.padding(contentPadding), viewModel = settingsViewModel)
            }
        }
    }
}

