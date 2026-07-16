package com.example.githubuserinfograb.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubuserinfograb.data.repository.GitHubApiService
import com.example.githubuserinfograb.presentation.screens.UserUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val apiService: GitHubApiService
) : ViewModel() {
    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Idle)
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()


    fun searchUser(username: String) {
        val normalizedUsername = username.trim()
        if (normalizedUsername.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = UserUiState.Loading

            runCatching {
                val user = apiService.getUserDetail(normalizedUsername)
                val repositories = apiService.getRepositories(normalizedUsername)
                user to repositories
            }.onSuccess { (userDetail, repositories) ->
                    _uiState.value = if (repositories.isEmpty()) {
                        UserUiState.Empty(userDetail)
                    } else {
                        UserUiState.UserLoaded(userDetail, repositories)
                    }
                }
                .onFailure { error ->
                    _uiState.value = if (error is HttpException && error.code() == 404) {
                        UserUiState.NotFound(normalizedUsername)
                    } else {
                        UserUiState.Error(error.message ?: "Failed to load user details")
                    }
                }
        }
    }

    fun clearSelectedUser() {
        _uiState.value = UserUiState.Idle
    }
}
