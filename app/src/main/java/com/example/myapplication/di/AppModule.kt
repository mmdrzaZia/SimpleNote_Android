package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.auth.TokenStore
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.NoteDao
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.data.remote.AuthApi
import com.example.myapplication.data.remote.NotesApi
import com.example.myapplication.data.remote.okhttp.AuthInterceptor
import com.example.myapplication.data.remote.okhttp.TokenRefreshAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "http://10.0.2.2:8000/"

    @Provides @Singleton
    fun provideTokenStore(@ApplicationContext ctx: Context): TokenStore = TokenStore(ctx)

    @Provides @Singleton
    fun provideLogger(): HttpLoggingInterceptor =
        HttpLoggingInterceptor { message -> android.util.Log.d("HTTP", message) }
            .apply { level = HttpLoggingInterceptor.Level.BODY }

    @Provides @Singleton @Named("publicClient")
    fun providePublicClient(
        logger: HttpLoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logger)
        .build()

    @Provides @Singleton @Named("publicRetrofit")
    fun providePublicRetrofit(
        @Named("publicClient") client: OkHttpClient
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides @Singleton
    fun provideAuthApi(@Named("publicRetrofit") retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides @Singleton @Named("publicApi")
    fun providePublicApi(@Named("publicRetrofit") retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)

    @Provides @Singleton @Named("authedClient")
    fun provideAuthedClient(
        logger: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenRefreshAuthenticator
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(logger)
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    @Provides @Singleton @Named("authedRetrofit")
    fun provideAuthedRetrofit(
        @Named("authedClient") client: OkHttpClient
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides @Singleton
    fun provideNotesApi(@Named("authedRetrofit") retrofit: Retrofit): NotesApi =
        retrofit.create(NotesApi::class.java)

    @Provides @Singleton @Named("authedApi")
    fun provideAuthedApi(@Named("authedRetrofit") retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)

    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "notes.db").build()

    @Provides
    fun provideNoteDao(db: AppDatabase): NoteDao = db.noteDao()
}
