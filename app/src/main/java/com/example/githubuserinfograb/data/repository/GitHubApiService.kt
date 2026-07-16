package com.example.githubuserinfograb.data.repository

import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import retrofit2.http.GET
import retrofit2.http.Path

interface GitHubApiService {

    // First 2 methods used by UserScreen(UserViewModel) for showing all repositories for one user
    // The last method used by RepositoryDetailScreen(RepositoryDetailViewModel) for showing detail info of one repository


    // GitHub api for ‘Get a user’，Get /users/{username}
    // https://docs.github.com/en/rest/users/users?apiVersion=2026-03-10#get-a-user
    @GET("users/{username}")
    suspend fun getUserDetail(
        @Path("username") username: String
    ): UserDetailDto

    // GitHub api for ‘Get list of repositories for one user’，Get /users/{username}/repos
    // https://docs.github.com/en/rest/repos/repos?apiVersion=2026-03-10#list-repositories-for-a-user
    @GET("users/{username}/repos")
    suspend fun getRepositories(
        @Path("username") username: String
    ): List<RepositoryDto>


    // GitHub api for ‘Get detail info of one repository for one user’，Get /repos/{owner}/{repo}
    // https://docs.github.com/en/rest/repos/repos?apiVersion=2026-03-10#get-a-repository
    @GET("repos/{owner}/{repository}")
    suspend fun getRepository(
        @Path("owner") owner: String,
        @Path("repository") repository: String
    ): RepositoryDto


}
