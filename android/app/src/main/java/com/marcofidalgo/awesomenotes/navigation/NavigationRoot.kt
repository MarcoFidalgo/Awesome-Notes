package com.marcofidalgo.awesomenotes.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.marcofidalgo.auth.navigation.AuthRoute
import com.marcofidalgo.auth.ui.login.LoginScreen
import com.marcofidalgo.auth.ui.screens.register.RegisterScreen
import com.marcofidalgo.notes.navigation.NotesRoute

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
                    backstack.add(NotesRoute.NotesList)
                }
            )
        }

        entry<AuthRoute.Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    backstack.removeLastOrNull()
                },
                onRegisterSuccess = { userId ->
                    backstack.add(NotesRoute.NotesList)
                }
            )
        }

        entry<NotesRoute.NotesList> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Notes List Screen")
            }
        }

        entry<NotesRoute.NoteDetail> { key ->
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Note Detail Screen: ${key.noteId}")
            }
        }
    }

    NavDisplay(
        backStack = backstack,
        onBack = { backstack.removeLastOrNull() },
        entryProvider = entryProvider,
        modifier = modifier
    )
}
