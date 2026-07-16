package com.example.githubuserinfograb.data.repository

import com.example.githubuserinfograb.data.model.local.RepositoryDao
import com.example.githubuserinfograb.data.model.local.UserDao
import com.example.githubuserinfograb.data.model.local.toDto
import com.example.githubuserinfograb.data.model.local.toEntity
import com.example.githubuserinfograb.data.model.local.toUserDetailDto
import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import com.example.githubuserinfograb.di.RemoteApi
import javax.inject.Inject

class CachingGitHubApiService @Inject constructor(
    @param:RemoteApi private val remoteApi: GitHubApiService,// Network-only implementation of GitHubApiService,Injected by provideRemoteGitHubApiService in NetworkModule
    private val userDao: UserDao,
    private val repositoryDao: RepositoryDao
) : GitHubApiService {
    override suspend fun getUserDetail(username: String): UserDetailDto =
        try {
            // Get data from remote server then save it locally
            // If network error,try get the data from db
            remoteApi.getUserDetail(username).also { user ->
                userDao.upsert(user.toEntity())
            }
        } catch (networkError: Exception) {
            userDao.getByLogin(username)?.toUserDetailDto() ?: throw networkError
        }

    override suspend fun getRepositories(username: String): List<RepositoryDto> =
        try {
            // Get data from remote server then save it locally
            // If network error,try get the data from db
            remoteApi.getRepositories(username).also { repositories ->
                repositoryDao.replaceForOwner(
                    owner = username,
                    repositories = repositories.map { it.toEntity(username) }
                )
            }
        } catch (networkError: Exception) {
            repositoryDao.getByOwner(username).map { it.toDto() }
                .ifEmpty { throw networkError }
        }

    override suspend fun getRepository(
        owner: String,
        repository: String
    ): RepositoryDto =
        try {
            // Get data from remote server then save it locally
            // If network error,try get the data from db
            remoteApi.getRepository(owner, repository).also { result ->
                repositoryDao.upsert(result.toEntity(owner))
            }
        } catch (networkError: Exception) {
            repositoryDao.get(owner, repository)?.toDto() ?: throw networkError
        }
}
