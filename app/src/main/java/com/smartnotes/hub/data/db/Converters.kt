package com.smartnotes.hub.data.db

import androidx.room.TypeConverter
import com.smartnotes.hub.domain.AssigneeType
import com.smartnotes.hub.domain.ItemStatus
import com.smartnotes.hub.domain.NoteContext
import com.smartnotes.hub.domain.NoteType
import com.smartnotes.hub.domain.RecurrenceUnit

class Converters {
    @TypeConverter
    fun fromContext(value: NoteContext): String = value.name

    @TypeConverter
    fun toContext(value: String): NoteContext = NoteContext.valueOf(value)

    @TypeConverter
    fun fromType(value: NoteType): String = value.name

    @TypeConverter
    fun toType(value: String): NoteType = NoteType.valueOf(value)

    @TypeConverter
    fun fromStatus(value: ItemStatus): String = value.name

    @TypeConverter
    fun toStatus(value: String): ItemStatus = ItemStatus.valueOf(value)

    @TypeConverter
    fun fromAssignee(value: AssigneeType): String = value.name

    @TypeConverter
    fun toAssignee(value: String): AssigneeType = AssigneeType.valueOf(value)

    @TypeConverter
    fun fromRecurrenceUnit(value: RecurrenceUnit): String = value.name

    @TypeConverter
    fun toRecurrenceUnit(value: String): RecurrenceUnit = RecurrenceUnit.valueOf(value)
}
