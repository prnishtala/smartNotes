package com.smartnotes.hub

import android.app.Application
import com.smartnotes.hub.data.db.SmartNotesDatabase
import com.smartnotes.hub.data.repo.BackupRepository
import com.smartnotes.hub.data.repo.FollowUpRepository
import com.smartnotes.hub.data.repo.ForumRepository
import com.smartnotes.hub.data.repo.NoteRepository
import com.smartnotes.hub.data.repo.PeopleRepository
import com.smartnotes.hub.data.repo.RecurrenceRepository
import com.smartnotes.hub.notification.NotificationHelper
import com.smartnotes.hub.notification.ReminderScheduler

class SmartNotesApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        container = AppContainer(this)
        container.reminderScheduler.scheduleRecurrenceProcessing()
    }
}

class AppContainer(application: Application) {
    val database: SmartNotesDatabase = SmartNotesDatabase.create(application)
    val reminderScheduler = ReminderScheduler(application)

    val noteRepository = NoteRepository(database)
    val peopleRepository = PeopleRepository(database.peopleDao())
    val forumRepository = ForumRepository(database.forumDao())
    val followUpRepository = FollowUpRepository(database.followUpDao(), reminderScheduler)
    val recurrenceRepository = RecurrenceRepository(database.recurrenceDao())
    val backupRepository = BackupRepository(application)

    val sessionManager = SessionManager()
}
