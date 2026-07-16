package com.example.githubuserinfograb.viewModel

import com.example.githubuserinfograb.presentation.screens.UserUiState
import com.example.githubuserinfograb.testutil.FakeGitHubApiService
import com.example.githubuserinfograb.testutil.MainDispatcherRule
import com.example.githubuserinfograb.testutil.testRepository
import com.example.githubuserinfograb.testutil.testUserDetail
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun searchUser_success_updatesUserAndRepositories() = runTest {
        val user = testUserDetail()
        val repositories = listOf(testRepository())
        val api = FakeGitHubApiService().apply {
            userDetailResult = Result.success(user)
            repositoriesResult = Result.success(repositories)
        }
        val viewModel = UserViewModel(api)

        viewModel.searchUser("  octocat  ")

        assertEquals("octocat", api.requestedUsername)
        assertEquals(UserUiState.UserLoaded(user, repositories), viewModel.uiState.value)
    }

    @Test
    fun searchUser_failure_setsErrorMessage() = runTest {
        val api = FakeGitHubApiService().apply {
            userDetailResult = Result.failure(IllegalStateException("User not found"))
        }
        val viewModel = UserViewModel(api)

        viewModel.searchUser("missing-user")

        assertEquals(UserUiState.Error("User not found"), viewModel.uiState.value)
    }

    @Test
    fun searchUser_notFound_doesNotLoadRepositories() = runTest {
        val api = FakeGitHubApiService().apply {
            userDetailResult = Result.failure(
                HttpException(Response.error<Any>(404, "".toResponseBody()))
            )
        }
        val viewModel = UserViewModel(api)

        viewModel.searchUser("missing-user")

        assertEquals(UserUiState.NotFound("missing-user"), viewModel.uiState.value)
        assertEquals(0, api.getRepositoriesCallCount)
    }

    @Test
    fun searchUser_withoutRepositories_setsEmptyState() = runTest {
        val user = testUserDetail()
        val api = FakeGitHubApiService().apply {
            userDetailResult = Result.success(user)
            repositoriesResult = Result.success(emptyList())
        }
        val viewModel = UserViewModel(api)

        viewModel.searchUser("octocat")

        assertEquals(UserUiState.Empty(user), viewModel.uiState.value)
    }

    @Test
    fun searchUser_blankInput_doesNotCallApi() = runTest {
        val api = FakeGitHubApiService()
        val viewModel = UserViewModel(api)
        val initialState = viewModel.uiState.value

        viewModel.searchUser("   ")

        assertNull(api.requestedUsername)
        assertEquals(initialState, viewModel.uiState.value)
    }



    @Test
    fun clearSelectedUser_removesUserAndRepositories() = runTest {
        val api = FakeGitHubApiService().apply {
            userDetailResult = Result.success(testUserDetail())
            repositoriesResult = Result.success(listOf(testRepository()))
        }
        val viewModel = UserViewModel(api)
        viewModel.searchUser("octocat")

        viewModel.clearSelectedUser()

        assertEquals(UserUiState.Idle, viewModel.uiState.value)
    }
}
