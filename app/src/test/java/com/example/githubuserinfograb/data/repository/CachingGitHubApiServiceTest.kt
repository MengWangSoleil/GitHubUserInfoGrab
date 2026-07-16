package com.example.githubuserinfograb.data.repository

import com.example.githubuserinfograb.data.model.local.toEntity
import com.example.githubuserinfograb.testutil.FakeRemoteGitHubApiService
import com.example.githubuserinfograb.testutil.RoomDatabaseTest
import com.example.githubuserinfograb.testutil.testRepository
import com.example.githubuserinfograb.testutil.testUserDetail
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CachingGitHubApiServiceTest : RoomDatabaseTest() {
    @Test
    fun userDetail_networkSuccess_returnsAndCachesResult() = runTest {
        val expected = testUserDetail()
        val service = createService(
            FakeRemoteGitHubApiService().apply {
                userDetailResult = Result.success(expected)
            }
        )

        assertEquals(expected, service.getUserDetail("octocat"))
        assertEquals(expected.toEntity(), database.userDao().getByLogin("octocat"))
    }

    @Test
    fun userDetail_networkFailure_returnsCachedResult() = runTest {
        val cached = testUserDetail()
        database.userDao().upsert(cached.toEntity())
        val service = createService(failingRemote())

        assertEquals(cached, service.getUserDetail("octocat"))
    }

    @Test
    fun repositories_networkSuccess_replaceAndCacheResults() = runTest {
        val repositories = listOf(testRepository(1L, "one"), testRepository(2L, "two"))
        val service = createService(
            FakeRemoteGitHubApiService().apply {
                repositoriesResult = Result.success(repositories)
            }
        )

        assertEquals(repositories, service.getRepositories("octocat"))
        Assert.assertEquals(2, database.repositoryDao().getByOwner("octocat").size)
    }

    @Test
    fun repository_networkFailure_returnsCachedResult() = runTest {
        val cached = testRepository()
        database.repositoryDao().upsert(cached.toEntity("octocat"))
        val service = createService(failingRemote())

        assertEquals(cached, service.getRepository("octocat", "hello-world"))
    }

    private fun createService(remote: GitHubApiService) = CachingGitHubApiService(
        remoteApi = remote,
        userDao = database.userDao(),
        repositoryDao = database.repositoryDao()
    )

    private fun failingRemote() = FakeRemoteGitHubApiService().apply {
        val error = IllegalStateException("Offline")
        userDetailResult = Result.failure(error)
        repositoriesResult = Result.failure(error)
        repositoryResult = Result.failure(error)
    }
}
