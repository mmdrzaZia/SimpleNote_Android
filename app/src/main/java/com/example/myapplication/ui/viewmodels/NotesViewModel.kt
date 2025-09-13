package com.example.myapplication.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.myapplication.data.local.NoteEntity
import com.example.myapplication.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repo: NoteRepository
) : ViewModel() {

    private val query = MutableStateFlow<String?>(null)

    val notes: Flow<PagingData<NoteEntity>> =
        query.flatMapLatest { q -> repo.paging(q) }.cachedIn(viewModelScope)

    init { refresh() }

    fun setQuery(value: String) {
        query.value = value.ifBlank { null }
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        repo.syncAll(query.value)
    }

    fun add(title: String, description: String) = viewModelScope.launch {
        repo.add(title, description)
        refresh()
    }

    fun update(id: Int, title: String, description: String) = viewModelScope.launch {
        repo.update(id, title, description)
        refresh()
    }

    fun delete(id: Int) = viewModelScope.launch {
        repo.delete(id)
        refresh()
    }

    fun noteFlow(id: Int): kotlinx.coroutines.flow.Flow<NoteEntity?> = repo.observeNote(id)

}
