package com.marcofidalgo.notes.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcofidalgo.designsystem.UiEffect
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.network.data.remote.util.NetworkResult
import com.marcofidalgo.network.data.repository.NoteRepository
import com.marcofidalgo.notes.domain.location.LocationTracker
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
import com.marcofidalgo.localisation.R as LR

data class NoteDetailUiState(
    val title: String = "",
    val content: String = "",
    val useCurrentLocation: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val loadError: UiText? = null,
    val saveError: UiText? = null
)

@HiltViewModel(assistedFactory = NoteDetailViewModel.Factory::class)
class NoteDetailViewModel @AssistedInject constructor(
    @Assisted("userId") private val userId: String,
    @Assisted("noteId") private val noteId: String?,
    private val locationTracker: LocationTracker,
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

    private val _uiState = MutableStateFlow(
        NoteDetailUiState(
            title = if (savedStateHandle.get<String>(KEY_NOTE_ID) == noteId) savedStateHandle[KEY_TITLE] ?: "" else "",
            content = if (savedStateHandle.get<String>(KEY_NOTE_ID) == noteId) savedStateHandle[KEY_CONTENT] ?: "" else "",
            useCurrentLocation = savedStateHandle.get<String>(KEY_NOTE_ID) == noteId && (savedStateHandle[KEY_LOCATION] ?: false)
        )
    )
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<UiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    val isEditing: Boolean get() = noteId != null

    init {
        val savedNoteId = savedStateHandle.get<String>(KEY_NOTE_ID)
        if (savedNoteId != noteId) {
            clearSavedState()
            savedStateHandle[KEY_NOTE_ID] = noteId
        }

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
                            latitude = note.latitude,
                            longitude = note.longitude,
                            isLoading = false
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = UiText.Resource(LR.string.failed_load_note)
                        )
                    }
                }

                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = UiText.Resource(LR.string.exception_network_connection_failed)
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

    fun onLocationToggled(enabled: Boolean, hasPermission: Boolean) {
        if (enabled) {
            if (hasPermission) {
                fetchAndSetLocation()
            }
        } else {
            setLocation(false, null, null)
        }
    }

    fun onPermissionResult(isGranted: Boolean) {
        if (isGranted) {
            fetchAndSetLocation()
        } else {
            setLocation(false, null, null)
        }
    }

    private fun fetchAndSetLocation() {
        viewModelScope.launch {
            val coordinates = locationTracker.getCurrentLocation()
            setLocation(true, coordinates?.first, coordinates?.second)
        }
    }

    private fun setLocation(enabled: Boolean, lat: Double?, lon: Double?) {
        savedStateHandle[KEY_LOCATION] = enabled
        _uiState.update {
            it.copy(
                useCurrentLocation = enabled,
                latitude = if (enabled) lat else null,
                longitude = if (enabled) lon else null
            )
        }
    }

    fun saveNote() {
        val state = _uiState.value
        if (state.isSaving) return

        if (state.title.isBlank()) {
            _uiState.update { it.copy(saveError = UiText.Resource(LR.string.title_cannot_be_blank)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }

            val latitude = if (state.useCurrentLocation) state.latitude else null
            val longitude = if (state.useCurrentLocation) state.longitude else null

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
                    clearSavedState()
                    _uiState.update {
                        NoteDetailUiState(
                            title = "",
                            content = "",
                            useCurrentLocation = false,
                            latitude = null,
                            longitude = null,
                            isSaving = false
                        )
                    }

                    val successMsgRes = if (isEditing) LR.string.success_update_note else LR.string.success_create_note

                    _effect.send(UiEffect.ShowSnackbar(UiText.Resource(successMsgRes)))
                    _effect.send(UiEffect.NavigateBack)
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveError = UiText.Resource(LR.string.failed_save_note)
                        )
                    }
                }

                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveError = UiText.Resource(LR.string.exception_network_connection_failed)
                        )
                    }
                }

                is NetworkResult.Loading -> {}
            }
        }
    }

    private fun clearSavedState() {
        savedStateHandle.remove<String>(KEY_NOTE_ID)
        savedStateHandle.remove<String>(KEY_TITLE)
        savedStateHandle.remove<String>(KEY_CONTENT)
        savedStateHandle.remove<Boolean>(KEY_LOCATION)
    }

    private companion object {
        const val KEY_NOTE_ID = "noteId"
        const val KEY_TITLE = "title"
        const val KEY_CONTENT = "content"
        const val KEY_LOCATION = "useCurrentLocation"
    }
}
