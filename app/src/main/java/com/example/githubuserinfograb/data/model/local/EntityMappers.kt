package com.example.githubuserinfograb.data.model.local

import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto

fun UserDetailDto.toEntity() = UserEntity(
    id = id,
    login = login,
    avatarUrl = avatarUrl,
    htmlUrl = "",
    type = "User",
    name = name
)

fun UserEntity.toUserDetailDto() = UserDetailDto(
    id = id,
    login = login,
    name = name,
    avatarUrl = avatarUrl
)

fun RepositoryDto.toEntity(owner: String) = RepositoryEntity(
    id = id,
    owner = owner,
    name = name,
    description = description,
    updatedAt = updatedAt,
    stars = stars,
    forks = forks
)

fun RepositoryEntity.toDto() = RepositoryDto(
    id = id,
    name = name,
    description = description,
    updatedAt = updatedAt,
    stars = stars,
    forks = forks
)
