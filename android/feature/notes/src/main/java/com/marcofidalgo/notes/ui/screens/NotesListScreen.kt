package com.marcofidalgo.notes.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.marcofidalgo.designsystem.UiEffect
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.designsystem.theme.AwesomeNotesTheme
import com.marcofidalgo.designsystem.ui.components.ErrorMessage
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.notes.ui.components.list.NoteItemCard
import com.marcofidalgo.notes.viewmodel.NotesListViewModel
import kotlinx.coroutines.flow.collectLatest
import com.marcofidalgo.localisation.R as LR

@Composable
fun NotesListScreen(
    userId: String,
    username: String?,
    onNoteClick: (noteId: String?) -> Unit,
    onLogout: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    viewModel: NotesListViewModel = hiltViewModel<NotesListViewModel, NotesListViewModel.Factory>(
        creationCallback = { factory -> factory.create(userId) }
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val noteToDelete by viewModel.noteToDelete.collectAsState()
    val isDeleting by viewModel.isDeleting.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadNotes()
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect -> // collectLatest: NOK if we want to collect multiple in a row
            when (effect) {
                is UiEffect.ShowSnackbar -> {
                    onShowSnackbar(effect.message.asString(context))
                }

                is UiEffect.NavigateBack -> Unit
            }
        }
    }

    NotesListContent(
        username = username,
        uiState = uiState,
        noteToDelete = noteToDelete,
        isDeleting = isDeleting,
        onNoteClick = onNoteClick,
        onLogout = onLogout,
        onRetry = { viewModel.loadNotes() },
        onDeleteNote = { note -> viewModel.onRequestDeleteNote(note) },
        onConfirmDelete = { viewModel.confirmDeleteNote() },
        onDismissDeleteDialog = { viewModel.onDismissDeleteDialog() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListContent(
    username: String? = null,
    uiState: UiState<List<NoteResponse>>,
    noteToDelete: NoteResponse? = null,
    isDeleting: Boolean = false,
    onNoteClick: (noteId: String?) -> Unit,
    onLogout: () -> Unit,
    onRetry: () -> Unit,
    onDeleteNote: (NoteResponse) -> Unit,
    onConfirmDelete: () -> Unit = {},
    onDismissDeleteDialog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            if (!username.isNullOrBlank()) {
                                Text(
                                    text = stringResource(LR.string.welcome_user, username),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = stringResource(LR.string.your_notes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = stringResource(LR.string.my_notes),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(LR.string.logout)
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { onNoteClick(null) }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(LR.string.add_note)
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (noteToDelete != null) {
                    AlertDialog(
                        onDismissRequest = {
                            if (!isDeleting) {
                                onDismissDeleteDialog()
                            }
                        },
                        title = {
                            Text(text = stringResource(LR.string.delete_note_confirmation_title))
                        },
                        text = {
                            Column {
                                Text(text = stringResource(LR.string.delete_note_confirmation_message))
                                if (isDeleting) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(36.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = onConfirmDelete,
                                enabled = !isDeleting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            ) {
                                if (isDeleting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onError,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(stringResource(LR.string.confirm))
                                }
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = onDismissDeleteDialog,
                                enabled = !isDeleting
                            ) {
                                Text(stringResource(LR.string.cancel))
                            }
                        }
                    )
                }

                when (uiState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    is UiState.Empty -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NoteAlt,
                                contentDescription = null,
                                modifier = Modifier.height(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(LR.string.no_notes_yet),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(LR.string.no_notes_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    is UiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            ErrorMessage(
                                message = uiState.message
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            TextButton(onClick = onRetry) {
                                Text(stringResource(LR.string.retry))
                            }
                        }
                    }

                    is UiState.Success -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.data) { note ->
                                NoteItemCard(
                                    note = note,
                                    onClick = { onNoteClick(note.id) },
                                    onDelete = { onDeleteNote(note) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
private fun NotesListLightPreview() {
    val sampleNotes = listOf(
        NoteResponse(
            id = "1",
            title = "Grocery List",
            content = "Milk, eggs, bread, and organic coffee.",
            latitude = 38.71,
            longitude = -9.13,
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        ),
        NoteResponse(
            id = "2",
            title = "Project Ideas",
            content = "Implement offline caching and maps integration for notes.",
            latitude = null,
            longitude = null,
            createdAt = "2025-02-17T13:00:00Z",
            updatedAt = "2025-02-17T13:30:00Z"
        )
    )
    AwesomeNotesTheme(darkTheme = false) {
        NotesListContent(
            username = "Marco",
            uiState = UiState.Success(sampleNotes),
            onNoteClick = {},
            onLogout = {},
            onRetry = {},
            onDeleteNote = {}
        )
    }
}

@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun NotesListDarkPreview() {
    val sampleNotes = listOf(
        NoteResponse(
            id = "1",
            title = "Grocery List",
            content = "Milk, eggs, bread, and organic coffee.",
            latitude = 38.71,
            longitude = -9.13,
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        )
    )
    AwesomeNotesTheme(darkTheme = true) {
        NotesListContent(
            username = "Marco",
            uiState = UiState.Success(sampleNotes),
            onNoteClick = {},
            onLogout = {},
            onRetry = {},
            onDeleteNote = {}
        )
    }
}

@Preview(name = "Empty State", showBackground = true)
@Composable
private fun NotesListEmptyPreview() {
    AwesomeNotesTheme {
        NotesListContent(
            uiState = UiState.Empty,
            onLogout = {},
            onNoteClick = {},
            onRetry = {},
            onDeleteNote = {}
        )
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun NotesListErrorPreview() {
    AwesomeNotesTheme {
        NotesListContent(
            uiState = UiState.Error(UiText.Resource(LR.string.exception_network_connection_failed)),
            onLogout = {},
            onNoteClick = {},
            onRetry = {},
            onDeleteNote = {}
        )
    }
}
