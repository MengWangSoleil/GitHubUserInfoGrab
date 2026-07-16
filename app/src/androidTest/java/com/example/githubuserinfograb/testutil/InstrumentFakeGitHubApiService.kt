package com.example.githubuserinfograb.testutil

import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import com.example.githubuserinfograb.data.repository.GitHubApiService

class InstrumentFakeGitHubApiService : GitHubApiService {
    var userDetail = screenTestUser()
    var repositories = listOf(screenTestRepository())
    var repository = screenTestRepository()
    var userDetailError: Throwable? = null
    var repositoryError: Throwable? = null

    override suspend fun getUserDetail(username: String): UserDetailDto {
        userDetailError?.let { throw it }
        return userDetail
    }

    override suspend fun getRepositories(username: String): List<RepositoryDto> = repositories

    override suspend fun getRepository(owner: String, repository: String): RepositoryDto {
        repositoryError?.let { throw it }
        return this.repository
    }
}

fun screenTestUser() = UserDetailDto(
    id = 1L,
    login = "octocat",
    name = "The Octocat",
    avatarUrl = "https://example.com/avatar.png"
)

fun screenTestRepository() = RepositoryDto(
    id = 1L,
    name = "hello-world",
    description = "Test repository description",
    updatedAt = "2026-07-15T10:00:00Z",
    stars = 42,
    forks = 7
)
