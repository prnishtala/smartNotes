package com.smartnotes.hub.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smartnotes.hub.data.dao.FollowUpDao
import com.smartnotes.hub.data.dao.ForumDao
import com.smartnotes.hub.data.dao.NoteDao
import com.smartnotes.hub.data.dao.PeopleDao
import com.smartnotes.hub.data.dao.RecurrenceDao
import com.smartnotes.hub.data.entity.FollowUpEntity
import com.smartnotes.hub.data.entity.ForumEntity
import com.smartnotes.hub.data.entity.NoteEntity
import com.smartnotes.hub.data.entity.NoteForumCrossRef
import com.smartnotes.hub.data.entity.NotePersonCrossRef
import com.smartnotes.hub.data.entity.PersonEntity
import com.smartnotes.hub.data.entity.RecurrenceInstanceEntity
import com.smartnotes.hub.data.entity.RecurrenceTemplateEntity
import com.smartnotes.hub.data.entity.ReminderEntity

@Database(
    entities = [
        NoteEntity::class,
        PersonEntity::class,
        ForumEntity::class,
        NotePersonCrossRef::class,
        NoteForumCrossRef::class,
        FollowUpEntity::class,
        RecurrenceTemplateEntity::class,
        RecurrenceInstanceEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SmartNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun peopleDao(): PeopleDao
    abstract fun forumDao(): ForumDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun recurrenceDao(): RecurrenceDao

    companion object {
        fun create(context: Context): SmartNotesDatabase {
            return Room.databaseBuilder(
                context,
                SmartNotesDatabase::class.java,
                "smart_notes.db"
            ).fallbackToDestructiveMigration().build()
        }
    }
}
