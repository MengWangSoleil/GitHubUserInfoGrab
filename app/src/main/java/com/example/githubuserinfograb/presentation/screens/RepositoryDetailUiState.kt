package com.example.githubuserinfograb.presentation.screens

import com.example.githubuserinfograb.data.model.remote.RepositoryDto

sealed interface RepositoryDetailUiState {
    data object Idle : RepositoryDetailUiState
    data object Loading : RepositoryDetailUiState
    data class Success(val repository: RepositoryDto) : RepositoryDetailUiState
    data class Error(val message: String) : RepositoryDetailUiState
}
