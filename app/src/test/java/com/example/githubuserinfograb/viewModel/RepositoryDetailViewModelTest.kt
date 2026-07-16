package com.example.githubuserinfograb.viewModel

import androidx.lifecycle.SavedStateHandle
import com.example.githubuserinfograb.presentation.screens.RepositoryDetailUiState
import com.example.githubuserinfograb.testutil.FakeGitHubApiService
import com.example.githubuserinfograb.testutil.MainDispatcherRule
import com.example.githubuserinfograb.testutil.testRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_success_loadsRepositoryDetails() = runTest {
        val repository = testRepository()
        val api = FakeGitHubApiService().apply {
            repositoryResult = Result.success(repository)
        }

        val viewModel = RepositoryDetailViewModel(savedStateHandle(), api)

        assertEquals("octocat", api.requestedRepositoryOwner)
        assertEquals("hello-world", api.requestedRepositoryName)
        assertEquals(RepositoryDetailUiState.Success(repository), viewModel.uiState.value)
    }

    @Test
    fun init_failure_setsErrorMessage() = runTest {
        val api = FakeGitHubApiService().apply {
            repositoryResult = Result.failure(IllegalStateException("Repository not found"))
        }

        val viewModel = RepositoryDetailViewModel(savedStateHandle(), api)

        assertEquals(
            RepositoryDetailUiState.Error("Repository not found"),
            viewModel.uiState.value
        )
    }

    @Test
    fun loadRepository_afterFailure_canRetrySuccessfully() = runTest {
        val api = FakeGitHubApiService().apply {
            repositoryResult = Result.failure(IllegalStateException("Network error"))
        }
        val viewModel = RepositoryDetailViewModel(savedStateHandle(), api)
        val repository = testRepository()
        api.repositoryResult = Result.success(repository)

        viewModel.loadRepository()

        assertEquals(RepositoryDetailUiState.Success(repository), viewModel.uiState.value)
    }

    private fun savedStateHandle() = SavedStateHandle(
        mapOf(
            "username" to "octocat",
            "repository" to "hello-world"
        )
    )
}
