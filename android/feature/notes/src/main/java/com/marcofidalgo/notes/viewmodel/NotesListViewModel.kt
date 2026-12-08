package com.marcofidalgo.notes.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesListViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userId: String = checkNotNull(savedStateHandle["userId"]) { "UserId is required for NotesList" }

    private val _uiState = MutableStateFlow<UiState<List<NoteResponse>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<NoteResponse>>> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    fun loadNotes() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = noteRepository.getNotes(userId)) {
                is NetworkResult.Success -> {
                    val notes = result.data
                    if (notes.isEmpty()) {
                        _uiState.value = UiState.Empty
                    } else {
                        _uiState.value = UiState.Success(notes)
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.value = UiState.Error(result.message ?: "Failed to load notes")
                }
                is NetworkResult.Exception -> {
                    _uiState.value = UiState.Error(result.throwable.localizedMessage ?: "Network error")
                }
                is NetworkResult.Loading -> {
                    _uiState.value = UiState.Loading
                }
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            when (val result = noteRepository.deleteNote(id = noteId, userId = userId)) {
                is NetworkResult.Success -> {
                    loadNotes()
                }
                is NetworkResult.Error -> {} // TODO
                is NetworkResult.Exception -> {} // TODO
                is NetworkResult.Loading -> {} // TODO
            }
        }
    }
}
