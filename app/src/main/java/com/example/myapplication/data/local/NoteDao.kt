package com.example.myapplication.data.local

import androidx.paging.PagingSource
import androidx.room.*

@Dao
interface NoteDao {
    @Query("""
        SELECT * FROM notes
        WHERE (:q IS NULL OR :q='' OR title LIKE '%' || :q || '%' OR description LIKE '%' || :q || '%')
        ORDER BY id DESC
    """)
    fun paging(q: String?): PagingSource<Int, NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(list: List<NoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM notes")
    suspend fun clear()

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeNote(id: Int): kotlinx.coroutines.flow.Flow<NoteEntity?>
}
