package com.example.githubuserinfograb.presentation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.githubuserinfograb.presentation.screens.RepositoryDetailScreen
import com.example.githubuserinfograb.presentation.screens.UserScreen

private const val USERS_ROUTE = "users"
private const val REPOSITORY_ROUTE = "repository/{username}/{repository}"

@Composable
fun GitHubApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = USERS_ROUTE
    ) {
        composable(USERS_ROUTE) {
            UserScreen(
                onRepositoryClick = { username, repository ->
                    //click specific item,show screen Repository Detail screen for it
                    navController.navigate(
                        "repository/${Uri.encode(username)}/${Uri.encode(repository)}"
                    )
                }
            )
        }

        composable(REPOSITORY_ROUTE) { backStackEntry ->
            val username = checkNotNull(backStackEntry.arguments?.getString("username"))
            val repository = checkNotNull(backStackEntry.arguments?.getString("repository"))
            RepositoryDetailScreen(
                username = username,
                repositoryName = repository,
                onBack = navController::navigateUp
            )
        }
    }
}
