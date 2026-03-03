package com.smartnotes.hub.data.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class NoteWithRelations(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NotePersonCrossRef::class,
            parentColumn = "noteId",
            entityColumn = "personId"
        )
    )
    val people: List<PersonEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteForumCrossRef::class,
            parentColumn = "noteId",
            entityColumn = "forumId"
        )
    )
    val forums: List<ForumEntity>,
    @Relation(parentColumn = "id", entityColumn = "noteId")
    val followUps: List<FollowUpEntity>
)
