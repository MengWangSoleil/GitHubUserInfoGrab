package com.example.githubuserinfograb.presentation.screens

import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto

sealed interface UserUiState {
    data object Idle : UserUiState //Default state
    data object Loading : UserUiState
    data class Empty(val user: UserDetailDto) : UserUiState
    data class NotFound(val username: String) : UserUiState
    data class Error(val message: String) : UserUiState

    data class UserLoaded(
        val user: UserDetailDto,
        val repositories: List<RepositoryDto>
    ) : UserUiState

}
