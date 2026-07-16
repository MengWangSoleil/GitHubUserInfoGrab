package com.example.githubuserinfograb.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubuserinfograb.data.repository.GitHubApiService
import com.example.githubuserinfograb.presentation.screens.RepositoryDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepositoryDetailViewModel @Inject constructor(
    private val apiService: GitHubApiService
) : ViewModel() {
    private val _uiState = MutableStateFlow<RepositoryDetailUiState>(
        RepositoryDetailUiState.Idle
    )
    val uiState: StateFlow<RepositoryDetailUiState> = _uiState.asStateFlow()

    fun loadRepository(username: String, repositoryName: String) {
        viewModelScope.launch {
            _uiState.value = RepositoryDetailUiState.Loading

            runCatching { apiService.getRepository(username, repositoryName) }
                .onSuccess { repository ->
                    _uiState.value = RepositoryDetailUiState.Success(repository)
                }
                .onFailure { error ->
                    _uiState.value = RepositoryDetailUiState.Error(
                        error.message ?: "Failed to load repository details"
                    )
                }
        }
    }
}
