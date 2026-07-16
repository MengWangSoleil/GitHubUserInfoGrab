package com.example.githubuserinfograb.viewModel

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
    fun loadRepository_success_loadsRepositoryDetails() = runTest {
        val repository = testRepository()
        val api = FakeGitHubApiService().apply {
            repositoryResult = Result.success(repository)
        }

        val viewModel = RepositoryDetailViewModel(api)

        viewModel.loadRepository("octocat", "hello-world")

        assertEquals("octocat", api.requestedRepositoryOwner)
        assertEquals("hello-world", api.requestedRepositoryName)
        assertEquals(RepositoryDetailUiState.Success(repository), viewModel.uiState.value)
    }

    @Test
    fun loadRepository_failure_setsErrorMessage() = runTest {
        val api = FakeGitHubApiService().apply {
            repositoryResult = Result.failure(IllegalStateException("Repository not found"))
        }

        val viewModel = RepositoryDetailViewModel(api)

        viewModel.loadRepository("octocat", "hello-world")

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
        val viewModel = RepositoryDetailViewModel(api)
        viewModel.loadRepository("octocat", "hello-world")
        val repository = testRepository()
        api.repositoryResult = Result.success(repository)

        viewModel.loadRepository("octocat", "hello-world")

        assertEquals(RepositoryDetailUiState.Success(repository), viewModel.uiState.value)
    }
}
