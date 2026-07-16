package com.example.githubuserinfograb.data.model.remote

import com.google.gson.annotations.SerializedName

// GitHub api for ‘Get detail info of one repository for one user’，Get /repos/{owner}/{repo}
// https://docs.github.com/en/rest/repos/repos?apiVersion=2026-03-10#get-a-repository
data class RepositoryDto(
    val id: Long,     //repository id
    val name: String, //repository name
    val description: String?, //repository description

    @SerializedName("updated_at")
    val updatedAt: String,  // repository updating time

    @SerializedName("stargazers_count")
    val stars: Int,       // how many stars this repository got

    @SerializedName("forks")
    val forks: Int   // how many fork times for this repository
)
