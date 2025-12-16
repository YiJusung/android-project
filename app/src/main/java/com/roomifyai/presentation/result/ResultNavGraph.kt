package com.roomifyai.presentation.result

import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.roomifyai.presentation.detail.DetailScreen
import com.roomifyai.presentation.loading.LoadingScreen

private const val RESULT_FLOW_ROUTE = "result_flow/{imageUri}/{styleIds}"

fun NavGraphBuilder.resultGraph(navController: NavController) {
    navigation(
        startDestination = "loading",
        route = "result_flow/{imageUri}/{styleIds}"
    ) {
        composable("loading") { backStackEntry ->
            val parentRoute = backStackEntry.destination.parent?.route ?: return@composable
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(parentRoute)
            }
            val viewModel: ResultViewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry)
            LoadingScreen(navController = navController, viewModel = viewModel)
        }
        composable("result") { backStackEntry ->
            val parentRoute = backStackEntry.destination.parent?.route ?: return@composable
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(parentRoute)
            }
            val viewModel: ResultViewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry)
            ResultScreen(navController = navController, viewModel = viewModel)
        }
        composable(
            route = "detail/{imageIndex}",
            arguments = listOf(navArgument("imageIndex") { type = androidx.navigation.NavType.IntType })
        ) { backStackEntry ->
            val parentRoute = backStackEntry.destination.parent?.route ?: return@composable
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(parentRoute)
            }
            val viewModel: ResultViewModel = androidx.hilt.navigation.compose.hiltViewModel(parentEntry)
            val index = backStackEntry.arguments?.getInt("imageIndex") ?: 0
            DetailScreen(
                navController = navController,
                imageIndex = index,
                viewModel = viewModel
            )
        }
    }
}
