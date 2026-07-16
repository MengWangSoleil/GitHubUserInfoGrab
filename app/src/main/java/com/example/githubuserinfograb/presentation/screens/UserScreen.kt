package com.example.githubuserinfograb.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import com.example.githubuserinfograb.viewModel.UserViewModel


@Composable
fun UserScreen(
    onRepositoryClick: (username: String, repository: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UserViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState() //Observe the state
    var username by remember { mutableStateOf("") }


    Column(modifier = modifier.fillMaxSize()) {
        // Top  bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color.Blue)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Take Home", //TODO : add string to resource string.xml
                color = Color.White
            )
        }

        // Input Info area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = username,
                onValueChange = { username = it }, //get input name
                modifier = Modifier.weight(1f),
                label = { Text("Enter a github user id") }, //TODO : add string to resource string.xml
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Magenta,
                    focusedLabelColor = Color.Magenta,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.width(16.dp))

            //Search Button
            Button(
                onClick = { viewModel.searchUser(username) },
                enabled = username.isNotBlank() && uiState !is UserUiState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.LightGray,
                    contentColor = Color.Gray
                )
            ) {
                Text("SEARCH", fontWeight = FontWeight.Bold)
            }
        }

        when (val state = uiState) {
            is UserUiState.Idle -> Unit
            is UserUiState.Loading -> LoadingContent()
            is UserUiState.Empty -> EmptyContent(state.user)
            is UserUiState.NotFound -> UserNotFoundDialog(
                username = state.username,
                onDismiss = viewModel::clearSelectedUser
            )
            is UserUiState.UserLoaded -> UserLoadedContent(state, onRepositoryClick)
            is UserUiState.Error -> ErrorContent(message = state.message, onRetry = { viewModel.searchUser(username) })
        }
    }
}

@Composable
private fun UserNotFoundDialog(
    username: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("User not found") },
        text = { Text("No GitHub user found for \"$username\".") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

@Composable
private fun UserLoadedContent(
    state: UserUiState.UserLoaded,
    onRepositoryClick: (username: String, repository: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = state.user.avatarUrl,
                    contentDescription = "${state.user.login} avatar",
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.user.name ?: state.user.login,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF757575)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        items(items = state.repositories, key = { repository -> repository.id }) {
            repository ->
                RepositoryCard(
                    repository = repository,
                    onClick = {
                        onRepositoryClick(state.user.login, repository.name)
                    }
                )
        }
    }
}

//Each row
@Composable
private fun RepositoryCard(repository: RepositoryDto, onClick: () -> Unit) {Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = repository.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF757575)
            )
            repository.description?.takeIf { it.isNotBlank() }?.let { description ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = description,
                    fontSize = 16.sp,
                    color = Color(0xFF757575)
                )
            }
        }
    }
}

@Composable
private fun EmptyContent(user: UserDetailDto) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = user.avatarUrl,
            contentDescription = "${user.login} avatar",
            modifier = Modifier.size(120.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = user.name ?: user.login,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF757575)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "No public repositories found.",
            color = Color(0xFF757575)
        )
    }
}

//Only show progress bar
@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.Blue)
    }
}

//Show retry button and search it again
@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        //call viewModel.searchUser again
        Button(onClick = onRetry) {
            Text("RETRY")
        }
    }
}
