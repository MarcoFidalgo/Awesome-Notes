package com.marcofidalgo.notes.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
    onNoteClick: (noteId: String?) -> Unit,
    onLogout: () -> Unit,
    viewModel: NotesListViewModel = hiltViewModel<NotesListViewModel, NotesListViewModel.Factory>(
        creationCallback = { factory -> factory.create(userId) }
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadNotes()
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is UiEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.asString(context))
                }
            }
        }
    }

    NotesListContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNoteClick = onNoteClick,
        onLogout = onLogout,
        onRetry = { viewModel.loadNotes() },
        onDeleteNote = { noteId -> viewModel.deleteNote(noteId) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListContent(
    uiState: UiState<List<NoteResponse>>,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onNoteClick: (noteId: String?) -> Unit,
    onLogout: () -> Unit,
    onRetry: () -> Unit,
    onDeleteNote: (noteId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(LR.string.my_notes)) },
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                    onDelete = { onDeleteNote(note.id) }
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
