package com.marcofidalgo.notes.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import java.util.UUID
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcofidalgo.designsystem.UiEffect
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.designsystem.theme.AwesomeNotesTheme
import com.marcofidalgo.designsystem.ui.components.AwesomeTextField
import com.marcofidalgo.designsystem.ui.components.ErrorMessage
import com.marcofidalgo.designsystem.ui.components.AwesomeButton
import com.marcofidalgo.notes.ui.components.details.UseGpsLocationRow
import com.marcofidalgo.notes.viewmodel.NoteDetailUiState
import com.marcofidalgo.notes.viewmodel.NoteDetailViewModel
import com.marcofidalgo.localisation.R as LR

@Composable
fun NoteDetailScreen(
    userId: String,
    noteId: String?,
    onBackClick: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    viewModel: NoteDetailViewModel = hiltViewModel<NoteDetailViewModel, NoteDetailViewModel.Factory>(
        key = remember(noteId) { "$noteId-${UUID.randomUUID()}" },
        creationCallback = { factory -> factory.create(userId, noteId) }
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onPermissionResult(isGranted)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect -> // collectLatest: NOK if we want to collect multiple in a row
            when (effect) {
                is UiEffect.NavigateBack -> onBackClick()
                is UiEffect.ShowSnackbar -> onShowSnackbar(effect.message.asString(context))
            }
        }
    }

    NoteDetailContent(
        isEditing = viewModel.isEditing,
        uiState = uiState,
        onTitleChange = { viewModel.onTitleChanged(it) },
        onContentChange = { viewModel.onContentChanged(it) },
        onUseCurrentLocationChange = { checked ->
            if (checked) {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    viewModel.onLocationToggled(enabled = true, hasPermission = true)
                } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            } else {
                viewModel.onLocationToggled(enabled = false, hasPermission = false)
            }
        },
        onSaveClick = { viewModel.saveNote() },
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailContent(
    isEditing: Boolean,
    uiState: NoteDetailUiState,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onUseCurrentLocationChange: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Surface(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            },
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(if (isEditing) LR.string.edit_note else LR.string.new_note)) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(LR.string.back)
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        AwesomeTextField(
                            value = uiState.title,
                            onValueChange = onTitleChange,
                            label = stringResource(LR.string.title),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        AwesomeTextField(
                            value = uiState.content,
                            onValueChange = onContentChange,
                            label = stringResource(LR.string.content),
                            singleLine = false,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        UseGpsLocationRow(
                            useCurrentLocation = uiState.useCurrentLocation,
                            onUseCurrentLocationChange = onUseCurrentLocationChange
                        )

                        val errorMessage = uiState.loadError ?: uiState.saveError
                        errorMessage?.let {
                            Spacer(modifier = Modifier.height(12.dp))
                            ErrorMessage(message = it)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        AwesomeButton(
                            text = stringResource(if (isEditing) LR.string.update_note else LR.string.create_note),
                            onClick = onSaveClick,
                            isLoading = uiState.isSaving
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Light Mode - New Note", showBackground = true)
@Composable
private fun NoteDetailNewLightPreview() {
    AwesomeNotesTheme(darkTheme = false) {
        NoteDetailContent(
            isEditing = false,
            uiState = NoteDetailUiState(),
            onTitleChange = {},
            onContentChange = {},
            onUseCurrentLocationChange = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}

@Preview(
    name = "Dark Mode - Edit Note",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun NoteDetailEditDarkPreview() {
    AwesomeNotesTheme(darkTheme = true) {
        NoteDetailContent(
            isEditing = true,
            uiState = NoteDetailUiState(
                title = "Meeting Notes",
                content = "Discuss architecture and Q3 deliverables.",
                useCurrentLocation = true
            ),
            onTitleChange = {},
            onContentChange = {},
            onUseCurrentLocationChange = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun NoteDetailLoadingPreview() {
    AwesomeNotesTheme {
        NoteDetailContent(
            isEditing = true,
            uiState = NoteDetailUiState(isLoading = true),
            onTitleChange = {},
            onContentChange = {},
            onUseCurrentLocationChange = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun NoteDetailErrorPreview() {
    AwesomeNotesTheme {
        NoteDetailContent(
            isEditing = false,
            uiState = NoteDetailUiState(saveError = UiText.Resource(LR.string.title_cannot_be_blank)),
            onTitleChange = {},
            onContentChange = {},
            onUseCurrentLocationChange = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}
