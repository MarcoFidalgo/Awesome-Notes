package com.marcofidalgo.awesomenotes.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.marcofidalgo.auth.navigation.AuthRoute
import com.marcofidalgo.auth.ui.screens.LoginScreen
import com.marcofidalgo.auth.ui.screens.RegisterScreen
import com.marcofidalgo.notes.navigation.NotesRoute
import com.marcofidalgo.notes.ui.screens.NoteDetailScreen
import com.marcofidalgo.notes.ui.screens.NotesListScreen
import kotlinx.coroutines.launch

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    initialRoute: NavKey = AuthRoute.Login
) {
    val backstack = rememberNavBackStack(initialRoute)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showSnackbar: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    val entryProvider: (NavKey) -> NavEntry<NavKey> = entryProvider {
        entry<AuthRoute.Login> {
            LoginScreen(
                onNavigateToRegister = {
                    backstack.add(AuthRoute.Register)
                },
                onLoginSuccess = { userId, username ->
                    backstack.add(NotesRoute.NotesList(userId = userId, username = username))
                }
            )
        }

        entry<AuthRoute.Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    backstack.removeLastOrNull()
                },
                onRegisterSuccess = { userId, username ->
                    backstack.add(NotesRoute.NotesList(userId = userId, username = username))
                },
                onShowSnackbar = showSnackbar
            )
        }

        entry<NotesRoute.NotesList> { key ->
            NotesListScreen(
                userId = key.userId,
                username = key.username,
                onNoteClick = { noteId ->
                    backstack.add(NotesRoute.NoteDetail(noteId = noteId, userId = key.userId, username = key.username))
                },
                onLogout = {
                    backstack.clear()
                    backstack.add(AuthRoute.Login)
                },
                onShowSnackbar = showSnackbar
            )
        }

        entry<NotesRoute.NoteDetail> { key ->
            NoteDetailScreen(
                userId = key.userId,
                noteId = key.noteId,
                onBackClick = {
                    backstack.removeLastOrNull()
                },
                onShowSnackbar = showSnackbar
            )
        }
    }

    Box(modifier = modifier) {
        NavDisplay(
            backStack = backstack,
            onBack = { backstack.removeLastOrNull() },
            entryProvider = entryProvider,
            modifier = modifier
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
        )
    }
}
