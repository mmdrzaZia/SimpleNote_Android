package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.Note
import com.example.myapplication.data.remote.dto.NoteRequest
import com.example.myapplication.data.remote.dto.PaginatedNoteList
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotesApi {
    @GET("api/notes/")
    suspend fun list(
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null
    ): PaginatedNoteList

    @POST("api/notes/")
    suspend fun create(@Body body: NoteRequest): Note

    @GET("api/notes/{id}/")
    suspend fun retrieve(@Path("id") id: Int): Note

    @PUT("api/notes/{id}/")
    suspend fun update(@Path("id") id: Int, @Body body: NoteRequest): Note

    @PATCH("api/notes/{id}/")
    suspend fun patch(@Path("id") id: Int, @Body body: Map<String, Any>): Note

    @DELETE("api/notes/{id}/")
    suspend fun delete(@Path("id") id: Int)
}
