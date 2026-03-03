package com.smartnotes.hub.domain

enum class NoteContext {
    PROFESSIONAL,
    PERSONAL
}

enum class NoteType {
    DISCUSSION,
    TASK,
    CHECKLIST,
    EVENT,
    RECURRING
}

enum class ItemStatus {
    OPEN,
    IN_PROGRESS,
    COMPLETED,
    ARCHIVED
}

enum class AssigneeType {
    SELF,
    PERSON
}

enum class RecurrenceUnit {
    CUSTOM_DAYS,
    MONTHLY,
    YEARLY
}
