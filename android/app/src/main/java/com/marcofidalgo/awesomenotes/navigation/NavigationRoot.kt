package com.marcofidalgo.awesomenotes.navigation

import androidx.compose.runtime.Composable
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

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier,
    initialRoute: NavKey = AuthRoute.Login
) {
    val backstack = rememberNavBackStack(initialRoute)

    val entryProvider: (NavKey) -> NavEntry<NavKey> = entryProvider {
        entry<AuthRoute.Login> {
            LoginScreen(
                onNavigateToRegister = {
                    backstack.add(AuthRoute.Register)
                },
                onLoginSuccess = { userId ->
                    backstack.add(NotesRoute.NotesList(userId = userId))
                }
            )
        }

        entry<AuthRoute.Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    backstack.removeLastOrNull()
                },
                onRegisterSuccess = { userId ->
                    backstack.add(NotesRoute.NotesList(userId = userId))
                }
            )
        }

        entry<NotesRoute.NotesList> { key ->
            NotesListScreen(
                userId = key.userId,
                onNoteClick = { noteId ->
                    backstack.add(NotesRoute.NoteDetail(noteId = noteId, userId = key.userId))
                },
                onLogout = {
                    backstack.clear()
                    backstack.add(AuthRoute.Login)
                }
            )
        }

        entry<NotesRoute.NoteDetail> { key ->
            NoteDetailScreen(
                userId = key.userId,
                noteId = key.noteId,
                onBackClick = {
                    backstack.removeLastOrNull()
                }
            )
        }
    }

    NavDisplay(
        backStack = backstack,
        onBack = { backstack.removeLastOrNull() },
        entryProvider = entryProvider,
        modifier = modifier
    )
}
