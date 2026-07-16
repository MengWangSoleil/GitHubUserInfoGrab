package com.example.githubuserinfograb.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.material3.MaterialTheme
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubuserinfograb.presentation.screens.UserScreen
import com.example.githubuserinfograb.presentation.screens.UserUiState
import com.example.githubuserinfograb.testutil.InstrumentFakeGitHubApiService
import com.example.githubuserinfograb.viewModel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchUser_displaysProfile_andRepositoryClickOpensDetails() {
        val viewModel = UserViewModel(InstrumentFakeGitHubApiService())
        var selectedRepository: Pair<String, String>? = null
        composeRule.setContent {
            MaterialTheme {
                UserScreen(
                    onRepositoryClick = { owner, repository ->
                        selectedRepository = owner to repository
                    },
                    viewModel = viewModel
                )
            }
        }

        composeRule.onNodeWithText("Take Home").assertIsDisplayed()
        composeRule.onNodeWithText("Enter a github user id")
            .performTextInput("octocat")
        composeRule.onNodeWithText("SEARCH").assertIsEnabled().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is UserUiState.UserLoaded
        }
        composeRule.onNodeWithContentDescription("octocat avatar").assertIsDisplayed()
        composeRule.onNodeWithText("The Octocat").assertIsDisplayed()
        composeRule.onNodeWithText("hello-world").assertIsDisplayed().performClick()

        assertEquals("octocat" to "hello-world", selectedRepository)
    }

    @Test
    fun searchFailure_retryDisplaysUser() {
        val apiService = InstrumentFakeGitHubApiService().apply {
            userDetailError = IllegalStateException("Network unavailable")
        }
        val viewModel = UserViewModel(apiService)
        composeRule.setContent {
            MaterialTheme {
                UserScreen(onRepositoryClick = { _, _ -> }, viewModel = viewModel)
            }
        }

        composeRule.onNodeWithText("Enter a github user id").performTextInput("octocat")
        composeRule.onNodeWithText("SEARCH").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is UserUiState.Error
        }
        composeRule.onNodeWithText("RETRY").assertIsDisplayed()

        apiService.userDetailError = null
        composeRule.onNodeWithText("RETRY").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is UserUiState.UserLoaded
        }
        composeRule.onNodeWithText("The Octocat").assertIsDisplayed()
    }

    @Test
    fun searchUser_withoutRepositories_displaysEmptyMessage() {
        val apiService = InstrumentFakeGitHubApiService().apply {
            repositories = emptyList()
        }
        val viewModel = UserViewModel(apiService)
        composeRule.setContent {
            MaterialTheme {
                UserScreen(onRepositoryClick = { _, _ -> }, viewModel = viewModel)
            }
        }

        composeRule.onNodeWithText("Enter a github user id").performTextInput("octocat")
        composeRule.onNodeWithText("SEARCH").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is UserUiState.Empty
        }
        composeRule.onNodeWithText("The Octocat").assertIsDisplayed()
        composeRule.onNodeWithText("No public repositories found.").assertIsDisplayed()
    }
}
