package com.marcofidalgo.notes.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteDetailUiState(
    val title: String = "",
    val content: String = "",
    val useCurrentLocation: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val saveError: String? = null
)

@HiltViewModel(assistedFactory = NoteDetailViewModel.Factory::class)
class NoteDetailViewModel @AssistedInject constructor(
    @Assisted("userId") private val userId: String,
    @Assisted("noteId") private val noteId: String?,
    private val noteRepository: NoteRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("userId") userId: String,
            @Assisted("noteId") noteId: String?
        ): NoteDetailViewModel
    }

    var title: String
        get() = savedStateHandle[KEY_TITLE] ?: ""
        set(value) {
            savedStateHandle[KEY_TITLE] = value
        }

    var content: String
        get() = savedStateHandle[KEY_CONTENT] ?: ""
        set(value) {
            savedStateHandle[KEY_CONTENT] = value
        }

    var useCurrentLocation: Boolean
        get() = savedStateHandle[KEY_LOCATION] ?: false
        set(value) {
            savedStateHandle[KEY_LOCATION] = value
        }

    private val _uiState = MutableStateFlow(
        NoteDetailUiState(
            title = savedStateHandle[KEY_TITLE] ?: "",
            content = savedStateHandle[KEY_CONTENT] ?: "",
            useCurrentLocation = savedStateHandle[KEY_LOCATION] ?: false
        )
    )
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<UiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    sealed interface UiEffect {
        data object NavigateBack : UiEffect
        data class ShowToast(val message: String) : UiEffect
    }

    val isEditing: Boolean get() = noteId != null

    init {
        if (noteId != null && savedStateHandle.get<String>(KEY_TITLE) == null) {
            loadNote(noteId)
        }
    }

    private fun loadNote(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            when (val result = noteRepository.getNoteById(id, userId)) {
                is NetworkResult.Success -> {
                    val note = result.data
                    val loadedContent = note.content ?: ""
                    val hasLocation = note.latitude != null && note.longitude != null

                    savedStateHandle[KEY_TITLE] = note.title
                    savedStateHandle[KEY_CONTENT] = loadedContent
                    savedStateHandle[KEY_LOCATION] = hasLocation

                    _uiState.update {
                        it.copy(
                            title = note.title,
                            content = loadedContent,
                            useCurrentLocation = hasLocation,
                            isLoading = false
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.message ?: "Failed to load note"
                        )
                    }
                }

                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.throwable.localizedMessage ?: "Network error"
                        )
                    }
                }

                is NetworkResult.Loading -> {}
            }
        }
    }

    fun onTitleChanged(value: String) {
        savedStateHandle[KEY_TITLE] = value
        _uiState.update { it.copy(title = value, saveError = null) }
    }

    fun onContentChanged(value: String) {
        savedStateHandle[KEY_CONTENT] = value
        _uiState.update { it.copy(content = value) }
    }

    fun onLocationToggled(enabled: Boolean) {
        savedStateHandle[KEY_LOCATION] = enabled
        _uiState.update { it.copy(useCurrentLocation = enabled) }
    }

    fun saveNote() {
        val state = _uiState.value
        if (state.isSaving) return

        if (state.title.isBlank()) {
            _uiState.update { it.copy(saveError = "Title cannot be blank") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }

            val latitude = if (state.useCurrentLocation) 38.7167 else null
            val longitude = if (state.useCurrentLocation) -9.1333 else null

            val result = if (noteId != null) {
                noteRepository.updateNote(
                    id = noteId,
                    userId = userId,
                    title = state.title,
                    content = state.content.takeIf { it.isNotBlank() },
                    latitude = latitude,
                    longitude = longitude
                )
            } else {
                noteRepository.createNote(
                    userId = userId,
                    title = state.title,
                    content = state.content.takeIf { it.isNotBlank() },
                    latitude = latitude,
                    longitude = longitude
                )
            }

            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _effect.send(UiEffect.NavigateBack)
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveError = result.message ?: "Failed to save note"
                        )
                    }
                }

                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveError = result.throwable.localizedMessage ?: "Network error"
                        )
                    }
                }

                is NetworkResult.Loading -> {}
            }
        }
    }

    private companion object {
        const val KEY_TITLE = "title"
        const val KEY_CONTENT = "content"
        const val KEY_LOCATION = "useCurrentLocation"
    }
}
