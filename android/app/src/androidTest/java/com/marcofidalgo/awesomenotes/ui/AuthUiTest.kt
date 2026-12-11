package com.marcofidalgo.awesomenotes.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.marcofidalgo.auth.ui.screens.LoginContent
import com.marcofidalgo.designsystem.UiState
import com.marcofidalgo.designsystem.UiText
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.marcofidalgo.localisation.R as LR

@RunWith(AndroidJUnit4::class)
class AuthUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun loginContent_simulatesUserTypingAndSuccessfulLogin() {
        var loginClicked = false
        var registerClicked = false
        var currentUsername = ""
        var currentPassword = ""

        composeTestRule.setContent {
            LoginContent(
                username = currentUsername,
                password = currentPassword,
                uiState = null,
                onUsernameChange = { currentUsername = it },
                onPasswordChange = { currentPassword = it },
                onLoginClick = { loginClicked = true },
                onNavigateToRegister = { registerClicked = true }
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.welcome_back)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.sign_in_subtitle)).assertIsDisplayed()

        composeTestRule.onNodeWithText(context.getString(LR.string.username)).performTextInput("marco")
        composeTestRule.onNodeWithText(context.getString(LR.string.password)).performTextInput("securepassword")

        composeTestRule.onNodeWithText(context.getString(LR.string.sign_in)).performClick()
        assertTrue(loginClicked)

        composeTestRule.onNodeWithText(context.getString(LR.string.no_account_prompt)).performClick()
        assertTrue(registerClicked)
    }

    @Test
    fun loginContent_displaysErrorStateWhenLoginFails() {
        val errorMessage = "Invalid username or password"
        composeTestRule.setContent {
            LoginContent(
                username = "wronguser",
                password = "wrongpassword",
                uiState = UiState.Error(UiText.Dynamic(errorMessage)),
                onUsernameChange = {},
                onPasswordChange = {},
                onLoginClick = {},
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }

    @Test
    fun loginContent_displaysNetworkErrorWhenOffline() {
        val networkError = "Network connection failed"
        composeTestRule.setContent {
            LoginContent(
                username = "marco",
                password = "password123",
                uiState = UiState.Error(UiText.Dynamic(networkError)),
                onUsernameChange = {},
                onPasswordChange = {},
                onLoginClick = {},
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithText(networkError).assertIsDisplayed()
    }

    @Test
    fun loginContent_displaysLoadingStateDuringAuthentication() {
        composeTestRule.setContent {
            LoginContent(
                username = "marco",
                password = "password123",
                uiState = UiState.Loading,
                onUsernameChange = {},
                onPasswordChange = {},
                onLoginClick = {},
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.welcome_back)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(LR.string.sign_in)).assertDoesNotExist()
    }

    @Test
    fun loginContent_clickSignInWithEmptyFields() {
        var loginClicked = false

        composeTestRule.setContent {
            LoginContent(
                username = "",
                password = "",
                uiState = null,
                onUsernameChange = {},
                onPasswordChange = {},
                onLoginClick = { loginClicked = true },
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(LR.string.sign_in)).performClick()
        assertTrue(loginClicked)
    }
}
