package com.example.githubuserinfograb.testutil

import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import com.example.githubuserinfograb.data.repository.GitHubApiService

class FakeGitHubApiService : GitHubApiService {
    var userDetailResult: Result<UserDetailDto> = Result.success(testUserDetail())
    var repositoriesResult: Result<List<RepositoryDto>> = Result.success(emptyList())
    var repositoryResult: Result<RepositoryDto> = Result.success(testRepository())

    var requestedUsername: String? = null
    var getRepositoriesCallCount = 0
    var requestedRepositoryOwner: String? = null
    var requestedRepositoryName: String? = null

    override suspend fun getUserDetail(username: String): UserDetailDto {
        requestedUsername = username
        return userDetailResult.getOrThrow()
    }

    override suspend fun getRepositories(username: String): List<RepositoryDto> {
        getRepositoriesCallCount++
        requestedUsername = username
        return repositoriesResult.getOrThrow()
    }

    override suspend fun getRepository(
        owner: String,
        repository: String
    ): RepositoryDto {
        requestedRepositoryOwner = owner
        requestedRepositoryName = repository
        return repositoryResult.getOrThrow()
    }
}

fun testUserDetail(
    login: String = "octocat",
    name: String? = "The Octocat"
) = UserDetailDto(
    id = 1L,
    login = login,
    name = name,
    avatarUrl = "https://example.com/avatar.png"
)

fun testRepository(
    id: Long = 1L,
    name: String = "hello-world"
) = RepositoryDto(
    id = id,
    name = name,
    description = "Test repository",
    updatedAt = "2026-07-15T10:00:00Z",
    stars = 42,
    forks = 7
)
