package com.marcofidalgo.awesomenotes.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.notes.ui.screens.NoteDetailContent
import com.marcofidalgo.notes.ui.screens.NotesListContent
import com.marcofidalgo.notes.viewmodel.NoteDetailUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.marcofidalgo.localisation.R as LR

@RunWith(AndroidJUnit4::class)
class NotesUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun notesListContent_displaysNotesAndSimulatesNoteClick() {
        var clickedNoteId: String? = null
        val sampleNotes = listOf(
            NoteResponse(
                id = "note-1",
                title = "Grocery List",
                content = "Buy milk, eggs, bread",
                createdAt = "2025-02-17T12:00:00Z",
                updatedAt = "2025-02-17T12:00:00Z"
            )
        )

        composeTestRule.setContent {
            NotesListContent(
                uiState = UiState.Success(sampleNotes),
                onNoteClick = { clickedNoteId = it },
                onLogout = {},
                onRetry = {},
                onDeleteNote = {}
            )
        }

        composeTestRule.onNodeWithText("Grocery List").assertIsDisplayed()
        composeTestRule.onNodeWithText("Buy milk, eggs, bread").assertIsDisplayed()

        // Simulate user clicking on the note
        composeTestRule.onNodeWithText("Grocery List").performClick()
        assertEquals("note-1", clickedNoteId)
    }

    @Test
    fun notesListContent_simulatesDeleteNoteConfirmationDialog() {
        var confirmDeleteCalled = false
        val sampleNote = NoteResponse(
            id = "note-1",
            title = "Grocery List",
            content = "Buy milk",
            createdAt = "2025-02-17T12:00:00Z",
            updatedAt = "2025-02-17T12:00:00Z"
        )

        composeTestRule.setContent {
            NotesListContent(
                uiState = UiState.Success(listOf(sampleNote)),
                noteToDelete = sampleNote, // Dialog shown
                onNoteClick = {},
                onLogout = {},
                onRetry = {},
                onDeleteNote = {},
                onConfirmDelete = { confirmDeleteCalled = true },
                onDismissDeleteDialog = {}
            )
        }

        // Verify delete confirmation dialog title/message are displayed
        composeTestRule.onNodeWithText(context.getString(LR.string.delete_note_confirmation_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.delete_note_confirmation_message)).assertIsDisplayed()

        // Click Confirm button
        composeTestRule.onNodeWithText(context.getString(LR.string.confirm)).performClick()
        assertTrue(confirmDeleteCalled)
    }

    @Test
    fun notesListContent_displaysErrorStateAndRetryInteraction() {
        var retryClicked = false

        composeTestRule.setContent {
            NotesListContent(
                uiState = UiState.Error(UiText.Resource(LR.string.exception_network_connection_failed)),
                onNoteClick = {},
                onLogout = {},
                onRetry = { retryClicked = true },
                onDeleteNote = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.exception_network_connection_failed)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.retry)).performClick()
        assertTrue(retryClicked)
    }

    @Test
    fun noteDetailContent_simulatesNewNoteCreation() {
        var saveClicked = false
        val titleValue = "New Project Idea"
        val contentValue = "Develop offline caching."

        composeTestRule.setContent {
            NoteDetailContent(
                isEditing = false,
                uiState = NoteDetailUiState(title = titleValue, content = contentValue),
                onTitleChange = {},
                onContentChange = {},
                onUseCurrentLocationChange = {},
                onSaveClick = { saveClicked = true },
                onBackClick = {}
            )
        }

        // Verify "New Note" header and fields
        composeTestRule.onNodeWithText(context.getString(LR.string.new_note)).assertIsDisplayed()
        composeTestRule.onNodeWithText("New Project Idea").assertIsDisplayed()
        composeTestRule.onNodeWithText("Develop offline caching.").assertIsDisplayed()

        // Click Create Note button
        composeTestRule.onNodeWithText(context.getString(LR.string.create_note)).performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun noteDetailContent_simulatesEditingExistingNote() {
        var saveClicked = false

        composeTestRule.setContent {
            NoteDetailContent(
                isEditing = true,
                uiState = NoteDetailUiState(
                    title = "Existing Note Title",
                    content = "Existing Content to Update",
                    useCurrentLocation = true
                ),
                onTitleChange = {},
                onContentChange = {},
                onUseCurrentLocationChange = {},
                onSaveClick = { saveClicked = true },
                onBackClick = {}
            )
        }

        // Verify "Edit Note" header and "Update Note" button
        composeTestRule.onNodeWithText(context.getString(LR.string.edit_note)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Existing Note Title").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.update_note)).performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun noteDetailContent_displaysValidationErrorWhenTitleIsBlank() {
        composeTestRule.setContent {
            NoteDetailContent(
                isEditing = false,
                uiState = NoteDetailUiState(
                    title = "",
                    content = "Some content",
                    saveError = UiText.Resource(LR.string.title_cannot_be_blank)
                ),
                onTitleChange = {},
                onContentChange = {},
                onUseCurrentLocationChange = {},
                onSaveClick = {},
                onBackClick = {}
            )
        }

        // Verify title cannot be blank error message is displayed
        composeTestRule.onNodeWithText(context.getString(LR.string.title_cannot_be_blank)).assertIsDisplayed()
    }
}
