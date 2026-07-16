package com.example.githubuserinfograb.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.githubuserinfograb.presentation.screens.RepositoryDetailScreen
import com.example.githubuserinfograb.presentation.screens.RepositoryDetailUiState
import com.example.githubuserinfograb.testutil.InstrumentFakeGitHubApiService
import com.example.githubuserinfograb.viewModel.RepositoryDetailViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositoryDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun repositoryDetails_displaysMetadata_andBackClickIsHandled() {
        val viewModel = RepositoryDetailViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf("username" to "octocat", "repository" to "hello-world")
            ),
            apiService = InstrumentFakeGitHubApiService()
        )
        var backClicked = false
        composeRule.setContent {
            MaterialTheme {
                RepositoryDetailScreen(
                    onBack = { backClicked = true },
                    viewModel = viewModel
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is RepositoryDetailUiState.Success
        }
        composeRule.onAllNodesWithText("hello-world").assertCountEquals(2)
        composeRule.onNodeWithText("Stars").assertIsDisplayed()
        composeRule.onNodeWithText("42").assertIsDisplayed()
        composeRule.onNodeWithText("Forks").assertIsDisplayed()
        composeRule.onNodeWithText("7").assertIsDisplayed()
        composeRule.onNodeWithText("2026-07-15 10:00:00").assertIsDisplayed()
        composeRule.onNodeWithText("Test repository description").assertIsDisplayed()

        composeRule.onNodeWithText("‹").performClick()
        assertTrue(backClicked)
    }

    @Test
    fun repositoryFailure_retryDisplaysDetails() {
        val apiService = InstrumentFakeGitHubApiService().apply {
            repositoryError = IllegalStateException("Network unavailable")
        }
        val viewModel = RepositoryDetailViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf("username" to "octocat", "repository" to "hello-world")
            ),
            apiService = apiService
        )
        composeRule.setContent {
            MaterialTheme {
                RepositoryDetailScreen(onBack = {}, viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is RepositoryDetailUiState.Error
        }
        composeRule.onNodeWithText("RETRY").assertIsDisplayed()

        apiService.repositoryError = null
        composeRule.onNodeWithText("RETRY").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value is RepositoryDetailUiState.Success
        }
        composeRule.onNodeWithText("Stars").assertIsDisplayed()
        composeRule.onNodeWithText("Test repository description").assertIsDisplayed()
    }
}
