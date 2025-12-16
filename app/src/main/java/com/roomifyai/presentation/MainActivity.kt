package com.roomifyai.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.roomifyai.presentation.home.HomeScreen
import com.roomifyai.presentation.result.resultGraph
import com.roomifyai.presentation.style.StyleSelectionScreen
import com.roomifyai.presentation.theme.RoomifyAiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RoomifyAiTheme {
                Surface {
                    RoomifyAiNavHost()
                }
            }
        }
    }
}

@Composable
private fun RoomifyAiNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController = navController)
        }

        composable(
            route = "photo_confirmation/{imageUri}",
            arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
        ) {
            com.roomifyai.presentation.photo.PhotoConfirmationScreen(navController = navController)
        }

        composable(
            route = "style_selection/{imageUri}",
            arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
        ) {
            StyleSelectionScreen(navController = navController)
        }

        resultGraph(navController = navController)
    }
}




