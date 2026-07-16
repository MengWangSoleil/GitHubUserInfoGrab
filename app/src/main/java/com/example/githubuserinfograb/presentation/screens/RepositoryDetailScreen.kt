package com.example.githubuserinfograb.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.viewModel.RepositoryDetailViewModel


@Composable
fun RepositoryDetailScreen(
    username: String,
    repositoryName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RepositoryDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val repository = (uiState as? RepositoryDetailUiState.Success)?.repository

    LaunchedEffect(username, repositoryName) {
        viewModel.loadRepository(username, repositoryName)
    }

    Column(modifier = modifier.fillMaxSize()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color.Blue)
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text(text = "<", color = Color.White, fontSize = 32.sp)
            }
            Text(
                text = repository?.name ?: "Repository details",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium
            )
        }

        when (val state = uiState) {
            is RepositoryDetailUiState.Idle -> Unit
            is RepositoryDetailUiState.Loading -> RepositoryLoadingContent()
            is RepositoryDetailUiState.Success -> RepositorySuccessContent(state.repository)
            is RepositoryDetailUiState.Error -> RepositoryErrorContent(
                message = state.message,
                onRetry = { viewModel.loadRepository(username, repositoryName) }
            )
        }
    }
}

@Composable
private fun RepositoryLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.Blue)
    }
}

@Composable
private fun RepositoryErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("RETRY")
        }
    }
}

@Composable
private fun RepositorySuccessContent(repository: RepositoryDto) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = repository.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RepositoryMetric(label = "Stars", value = repository.stars)
            RepositoryMetric(label = "Forks", value = repository.forks)
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Updated",
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Text(
            text = repository.updatedAt,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Description",
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Text(
            text = repository.description ?: "No description provided.",
            fontSize = 18.sp,
            lineHeight = 26.sp
        )
    }
}

@Composable
private fun RepositoryMetric(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.Gray)
    }
}
