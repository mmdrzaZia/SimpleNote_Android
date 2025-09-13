package com.example.myapplication.data.remote.dto

import com.example.myapplication.data.local.NoteEntity

data class NoteRequest(val title: String, val description: String)

data class Note(
    val id: Int,
    val title: String,
    val description: String,
    val created_at: String,
    val updated_at: String,
    val creator_name: String,
    val creator_username: String
)

data class PaginatedNoteList(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Note>
)

fun Note.toEntity(): NoteEntity =
    NoteEntity(
        id = id,
        title = title,
        description = description,
        created_at = created_at,
        updated_at = updated_at,
        creator_name = creator_name,
        creator_username = creator_username
    )
