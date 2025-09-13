package com.example.myapplication.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.myapplication.data.local.NoteDao
import com.example.myapplication.data.local.NoteEntity
import com.example.myapplication.data.remote.NotesApi
import com.example.myapplication.data.remote.dto.NoteRequest
import com.example.myapplication.data.remote.dto.toEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val api: NotesApi,
    private val dao: NoteDao
) {
    fun paging(search: String?): Flow<PagingData<NoteEntity>> =
        Pager(PagingConfig(pageSize = 20, enablePlaceholders = false)) { dao.paging(search) }.flow

    suspend fun syncPage(page: Int = 1, pageSize: Int = 20) {
        val res = api.list(page = page, pageSize = pageSize)
        val mapped = res.results.map {
            NoteEntity(
                id = it.id,
                title = it.title,
                description = it.description,
                created_at = it.created_at,
                updated_at = it.updated_at,
                creator_name = it.creator_name,
                creator_username = it.creator_username
            )
        }
        dao.upsertAll(mapped)
    }

    suspend fun create(title: String, description: String) {
        val res = api.create(NoteRequest(title, description))
        dao.upsert(
            NoteEntity(
                id = res.id,
                title = res.title,
                description = res.description,
                created_at = res.created_at,
                updated_at = res.updated_at,
                creator_name = res.creator_name,
                creator_username = res.creator_username
            )
        )
    }

    suspend fun update(id: Int, title: String, description: String) {
        val res = api.update(id, NoteRequest(title, description))
        dao.upsert(
            NoteEntity(
                id = res.id,
                title = res.title,
                description = res.description,
                created_at = res.created_at,
                updated_at = res.updated_at,
                creator_name = res.creator_name,
                creator_username = res.creator_username
            )
        )
    }

    suspend fun delete(id: Int) {
        api.delete(id)
        dao.deleteById(id)
    }

    suspend fun syncAll(search: String?) {
        val res = api.list(page = 1, pageSize = 20)
        val mapped = res.results.map { it.toEntity() }
        dao.clear()
        dao.upsertAll(mapped)
    }

    suspend fun add(title: String, description: String) {
        val created = api.create(NoteRequest(title, description))
        dao.upsert(created.toEntity())
    }

    fun observeNote(id: Int): kotlinx.coroutines.flow.Flow<NoteEntity?> = dao.observeNote(id)

}
