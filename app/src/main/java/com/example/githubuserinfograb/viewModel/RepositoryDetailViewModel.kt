package com.example.githubuserinfograb.viewModel

import androidx.lifecycle.SavedStateHandle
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
    savedStateHandle: SavedStateHandle,
    private val apiService: GitHubApiService
) : ViewModel() {
    private val username: String = checkNotNull(savedStateHandle["username"])
    private val repositoryName: String = checkNotNull(savedStateHandle["repository"])

    private val _uiState = MutableStateFlow<RepositoryDetailUiState>(
        RepositoryDetailUiState.Idle
    )
    val uiState: StateFlow<RepositoryDetailUiState> = _uiState.asStateFlow()

    init {
        loadRepository()
    }

    fun loadRepository() {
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
