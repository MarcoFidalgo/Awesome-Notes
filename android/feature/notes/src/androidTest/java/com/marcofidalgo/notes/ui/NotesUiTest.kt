package com.marcofidalgo.notes.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
    fun notesListContent_displaysNotesAndSimulatesNoteClickAndLogout() {
        var clickedNoteId: String? = null
        var logoutCalled = false

        val sampleNotes = listOf(
            NoteResponse(
                id = "note-1",
                title = "Grocery List with Special Characters !@#$%",
                content = "Buy milk, eggs, bread and very long multi-line text body for testing layout wrapping and truncation behavior in card components.",
                createdAt = "2025-02-17T12:00:00Z",
                updatedAt = "2025-02-17T12:00:00Z"
            )
        )

        composeTestRule.setContent {
            NotesListContent(
                username = "Marco",
                uiState = UiState.Success(sampleNotes),
                onNoteClick = { clickedNoteId = it },
                onLogout = { logoutCalled = true },
                onRetry = {},
                onDeleteNote = {}
            )
        }

        // Verify welcome greeting and your notes header are displayed
        composeTestRule.onNodeWithText(context.getString(LR.string.welcome_user, "Marco")).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.your_notes)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Grocery List with Special Characters !@#$%").assertIsDisplayed()

        // Simulate user clicking on the note
        composeTestRule.onNodeWithText("Grocery List with Special Characters !@#$%").performClick()
        assertEquals("note-1", clickedNoteId)

        // Simulate user clicking logout icon (content description "Logout")
        composeTestRule.onNodeWithContentDescription(context.getString(LR.string.logout)).performClick()
        assertTrue(logoutCalled)
    }

    @Test
    fun notesListContent_displaysEmptyState() {
        composeTestRule.setContent {
            NotesListContent(
                uiState = UiState.Empty,
                onNoteClick = {},
                onLogout = {},
                onRetry = {},
                onDeleteNote = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.no_notes_yet)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.no_notes_subtitle)).assertIsDisplayed()
    }

    @Test
    fun notesListContent_displaysLoadingState() {
        composeTestRule.setContent {
            NotesListContent(
                uiState = UiState.Loading,
                onNoteClick = {},
                onLogout = {},
                onRetry = {},
                onDeleteNote = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.my_notes)).assertIsDisplayed()
    }

    @Test
    fun notesListContent_simulatesDeleteNoteConfirmationDialogAndConfirm() {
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
                noteToDelete = sampleNote,
                onNoteClick = {},
                onLogout = {},
                onRetry = {},
                onDeleteNote = {},
                onConfirmDelete = { confirmDeleteCalled = true },
                onDismissDeleteDialog = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.delete_note_confirmation_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.confirm)).performClick()
        assertTrue(confirmDeleteCalled)
    }

    @Test
    fun notesListContent_simulatesDeleteNoteConfirmationDialogAndDismiss() {
        var dismissDeleteCalled = false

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
                noteToDelete = sampleNote,
                onNoteClick = {},
                onLogout = {},
                onRetry = {},
                onDeleteNote = {},
                onConfirmDelete = {},
                onDismissDeleteDialog = { dismissDeleteCalled = true }
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.delete_note_confirmation_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.cancel)).performClick()
        assertTrue(dismissDeleteCalled)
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
    fun noteDetailContent_simulatesNewNoteCreationAndGpsToggle() {
        var saveClicked = false
        var gpsToggled = false
        val titleValue = "New Project Idea #@!"
        val contentValue = "Develop offline caching with special characters & multiline support."

        composeTestRule.setContent {
            NoteDetailContent(
                isEditing = false,
                uiState = NoteDetailUiState(title = titleValue, content = contentValue, useCurrentLocation = false),
                onTitleChange = {},
                onContentChange = {},
                onUseCurrentLocationChange = { gpsToggled = it },
                onSaveClick = { saveClicked = true },
                onBackClick = {}
            )
        }

        // Verify "New Note" header and fields
        composeTestRule.onNodeWithText(context.getString(LR.string.new_note)).assertIsDisplayed()
        composeTestRule.onNodeWithText(titleValue).assertIsDisplayed()
        composeTestRule.onNodeWithText(contentValue).assertIsDisplayed()

        // Toggle GPS location checkbox (ON)
        composeTestRule.onNodeWithText(context.getString(LR.string.use_gps_location)).performClick()
        assertTrue(gpsToggled)

        // Click Create Note button
        composeTestRule.onNodeWithText(context.getString(LR.string.create_note)).performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun noteDetailContent_simulatesEditingExistingNoteAndSaveError() {
        var saveClicked = false
        val saveErrorMessage = UiText.Resource(LR.string.failed_save_note)

        composeTestRule.setContent {
            NoteDetailContent(
                isEditing = true,
                uiState = NoteDetailUiState(
                    title = "Existing Note Title",
                    content = "Existing Content to Update",
                    useCurrentLocation = true,
                    saveError = saveErrorMessage
                ),
                onTitleChange = {},
                onContentChange = {},
                onUseCurrentLocationChange = {},
                onSaveClick = { saveClicked = true },
                onBackClick = {}
            )
        }

        // Verify "Edit Note" header and save error message displayed
        composeTestRule.onNodeWithText(context.getString(LR.string.edit_note)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.failed_save_note)).assertIsDisplayed()

        // Click Update Note button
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
