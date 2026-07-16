package com.example.githubuserinfograb.presentation.screens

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.githubuserinfograb.viewModel.RepositoryDetailViewModel

private val DetailAppBarBlue = Color(0xFF3F51B5)

@Composable
fun RepositoryDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RepositoryDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val repository = (uiState as? RepositoryDetailUiState.Success)?.repository

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = DetailAppBarBlue, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Text(text = "‹", color = Color.White, fontSize = 40.sp)
                }
                Text(
                    text = repository?.name ?: "Repository details",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        when (val state = uiState) {
            RepositoryDetailUiState.Idle -> Unit
            RepositoryDetailUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = DetailAppBarBlue)
            }

            is RepositoryDetailUiState.Error -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = viewModel::loadRepository) {
                    Text("RETRY")
                }
            }

            is RepositoryDetailUiState.Success -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = state.repository.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RepositoryMetric(label = "Stars", value = state.repository.stars)
                    RepositoryMetric(label = "Forks", value = state.repository.forks)
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Updated",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF757575)
                )
                Text(
                    text = state.repository.updatedAt.toDisplayDate(),
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Description",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF757575)
                )
                Text(
                    text = state.repository.description ?: "No description provided.",
                    fontSize = 18.sp,
                    lineHeight = 26.sp
                )
            }
        }
    }
}

@Composable
private fun RepositoryMetric(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color(0xFF757575))
    }
}

private fun String.toDisplayDate(): String =
    replace("T", " ").removeSuffix("Z")
