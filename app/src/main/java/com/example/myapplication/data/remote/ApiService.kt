package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.ChangePasswordRequest
import com.example.myapplication.data.remote.dto.TokenObtainPairRequest
import com.example.myapplication.data.remote.dto.TokenObtainPair
import com.example.myapplication.data.remote.dto.TokenRefreshRequest
import com.example.myapplication.data.remote.dto.TokenRefresh
import com.example.myapplication.data.remote.dto.RegisterRequest
import com.example.myapplication.data.remote.dto.RegisterResponse
import com.example.myapplication.data.remote.dto.NoteRequest
import com.example.myapplication.data.remote.dto.Note
import com.example.myapplication.data.remote.dto.PaginatedNoteList
import com.example.myapplication.data.remote.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/token/")
    suspend fun token(@Body body: TokenObtainPairRequest): TokenObtainPair

    @POST("api/auth/token/refresh/")
    suspend fun refresh(@Body body: TokenRefreshRequest): TokenRefresh

    @POST("api/auth/register/")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    // ---- Notes ----
    @GET("api/notes/")
    suspend fun listNotes(
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null
    ): PaginatedNoteList

    @POST("api/notes/")
    suspend fun createNote(@Body body: NoteRequest): Note

    @GET("api/notes/{id}/")
    suspend fun getNote(@Path("id") id: Int): Note

    @PUT("api/notes/{id}/")
    suspend fun updateNote(@Path("id") id: Int, @Body body: NoteRequest): Note

    @PATCH("api/notes/{id}/")
    suspend fun patchNote(@Path("id") id: Int, @Body body: Map<String, Any>): Note

    @DELETE("api/notes/{id}/")
    suspend fun deleteNote(@Path("id") id: Int)

    @GET("api/auth/userinfo/")
    suspend fun me(): UserProfileDto

    @POST("api/auth/change-password/")
    suspend fun changePassword(@Body body: ChangePasswordRequest): retrofit2.Response<Unit>

}
