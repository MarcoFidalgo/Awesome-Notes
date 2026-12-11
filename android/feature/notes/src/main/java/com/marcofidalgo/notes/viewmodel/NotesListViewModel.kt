package com.marcofidalgo.notes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcofidalgo.designsystem.UiEffect
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.NoteRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import com.marcofidalgo.localisation.R as LR

@HiltViewModel(assistedFactory = NotesListViewModel.Factory::class)
class NotesListViewModel @AssistedInject constructor(
    @Assisted private val userId: String,
    private val noteRepository: NoteRepository
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(userId: String): NotesListViewModel
    }

    private val _uiState = MutableStateFlow<UiState<List<NoteResponse>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<NoteResponse>>> = _uiState.asStateFlow()

    private val _effect = Channel<UiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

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
                    _uiState.value = UiState.Error(UiText.Resource(LR.string.failed_load_notes))
                }

                is NetworkResult.Exception -> {
                    _uiState.value =
                        UiState.Error(UiText.Resource(LR.string.exception_network_connection_failed))
                }

                is NetworkResult.Loading -> {}
            }
        }
    }

    private val _noteToDelete = MutableStateFlow<NoteResponse?>(null)
    val noteToDelete: StateFlow<NoteResponse?> = _noteToDelete.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    fun onRequestDeleteNote(note: NoteResponse) {
        _noteToDelete.value = note
    }

    fun onDismissDeleteDialog() {
        if (!_isDeleting.value) {
            _noteToDelete.value = null
        }
    }

    fun confirmDeleteNote() {
        val note = _noteToDelete.value ?: return
        viewModelScope.launch {
            _isDeleting.value = true
            when (val result = noteRepository.deleteNote(id = note.id, userId = userId)) {
                is NetworkResult.Success -> {
                    _effect.send(UiEffect.ShowSnackbar(UiText.Resource(LR.string.success_delete_note)))
                    _isDeleting.value = false
                    _noteToDelete.value = null
                    loadNotes()
                }

                is NetworkResult.Error -> {
                    _effect.send(UiEffect.ShowSnackbar(UiText.Resource(LR.string.failed_delete_note)))
                    _isDeleting.value = false
                    _noteToDelete.value = null
                }

                is NetworkResult.Exception -> {
                    _effect.send(UiEffect.ShowSnackbar(UiText.Resource(LR.string.exception_network_connection_failed)))
                    _isDeleting.value = false
                    _noteToDelete.value = null
                }

                is NetworkResult.Loading -> {}
            }
        }
    }
}
