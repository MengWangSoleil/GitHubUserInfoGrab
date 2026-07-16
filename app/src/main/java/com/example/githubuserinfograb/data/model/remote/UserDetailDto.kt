package com.example.githubuserinfograb.data.model.remote

import com.google.gson.annotations.SerializedName

// GitHub api for ‘Get a user’，Get /users/{username}
// https://docs.github.com/en/rest/users/users?apiVersion=2026-03-10#get-a-user
data class UserDetailDto(
    val id: Long, // User ID
    val login: String, // Github login name
    val name: String?, // Displayed name

    @SerializedName("avatar_url")
    val avatarUrl: String //user pic url
)
