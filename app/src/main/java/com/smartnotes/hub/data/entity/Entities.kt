package com.smartnotes.hub.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.smartnotes.hub.domain.AssigneeType
import com.smartnotes.hub.domain.ItemStatus
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.domain.NoteType
import com.smartnotes.hub.domain.RecurrenceUnit

@Entity(
    tableName = "notes",
    indices = [Index("userId"), Index("context"), Index("status")]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val title: String,
    val description: String,
    val context: NoteContext,
    val type: NoteType,
    val status: ItemStatus = ItemStatus.OPEN,
    val createdAt: Long,
    val updatedAt: Long,
    val completedAt: Long? = null
)

@Entity(
    tableName = "people",
    indices = [Index(value = ["userId", "name"], unique = true)]
)
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val role: String = "",
    val contact: String = "",
    val createdAt: Long
)

@Entity(
    tableName = "forums",
    indices = [Index(value = ["userId", "name"], unique = true)]
)
data class ForumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val description: String = "",
    val recurrenceRule: String = "",
    val createdAt: Long
)

@Entity(
    tableName = "note_people",
    primaryKeys = ["noteId", "personId"],
    foreignKeys = [
        ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PersonEntity::class, parentColumns = ["id"], childColumns = ["personId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("personId")]
)
data class NotePersonCrossRef(
    val noteId: Long,
    val personId: Long,
    val status: ItemStatus = ItemStatus.OPEN
)

@Entity(
    tableName = "note_forums",
    primaryKeys = ["noteId", "forumId"],
    foreignKeys = [
        ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ForumEntity::class, parentColumns = ["id"], childColumns = ["forumId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("forumId")]
)
data class NoteForumCrossRef(
    val noteId: Long,
    val forumId: Long,
    val status: ItemStatus = ItemStatus.OPEN
)

@Entity(
    tableName = "followups",
    foreignKeys = [
        ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PersonEntity::class, parentColumns = ["id"], childColumns = ["assigneePersonId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("userId"), Index("noteId"), Index("assigneePersonId"), Index("dueAt"), Index("status")]
)
data class FollowUpEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val noteId: Long,
    val assigneeType: AssigneeType,
    val assigneePersonId: Long? = null,
    val title: String,
    val dueAt: Long,
    val remindAt: Long,
    val status: ItemStatus = ItemStatus.OPEN,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "recurrence_templates",
    indices = [Index("userId"), Index("nextDueAt")]
)
data class RecurrenceTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val title: String,
    val description: String,
    val context: NoteContext,
    val noteType: NoteType,
    val recurrenceUnit: RecurrenceUnit,
    val intervalValue: Int,
    val nextDueAt: Long,
    val isActive: Boolean = true,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "recurrence_instances",
    foreignKeys = [
        ForeignKey(entity = RecurrenceTemplateEntity::class, parentColumns = ["id"], childColumns = ["templateId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = NoteEntity::class, parentColumns = ["id"], childColumns = ["noteId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("templateId"), Index("noteId"), Index("status")]
)
data class RecurrenceInstanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: Long,
    val noteId: Long? = null,
    val dueAt: Long,
    val status: ItemStatus = ItemStatus.OPEN,
    val completedAt: Long? = null,
    val createdAt: Long
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(entity = FollowUpEntity::class, parentColumns = ["id"], childColumns = ["followUpId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("followUpId"), Index("triggerAt")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val followUpId: Long,
    val triggerAt: Long,
    val deliveredAt: Long? = null,
    val state: String = "scheduled"
)
