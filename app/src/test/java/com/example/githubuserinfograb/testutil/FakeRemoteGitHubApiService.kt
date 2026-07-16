package com.example.githubuserinfograb.testutil

import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import com.example.githubuserinfograb.data.repository.GitHubApiService

class FakeRemoteGitHubApiService : GitHubApiService {
    var userDetailResult: Result<UserDetailDto> = Result.success(testUserDetail())
    var repositoriesResult: Result<List<RepositoryDto>> = Result.success(emptyList())
    var repositoryResult: Result<RepositoryDto> = Result.success(testRepository())

    override suspend fun getUserDetail(username: String) =
        userDetailResult.getOrThrow()

    override suspend fun getRepositories(username: String) =
        repositoriesResult.getOrThrow()

    override suspend fun getRepository(owner: String, repository: String) =
        repositoryResult.getOrThrow()
}
