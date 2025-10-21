package com.example.android.xrfundamentals.mobile

import java.net.URLEncoder
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.android.xrfundamentals.HomeScreen
import com.example.android.xrfundamentals.videos.VideosUiState

@Composable
fun AppNavHost(
    videosUiState: VideosUiState,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier.fillMaxSize()
    ) {
        composable("home") {
            HomeScreen(
                videosUiState = videosUiState,
                onVideoClick = { video ->
                    val encodedUrl = URLEncoder.encode(video.url, "UTF-8")
                    navController.navigate("player?url=$encodedUrl&title=${video.title}")
                }
            )
        }

        composable("player?url={url}&title={title}") { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url") ?: ""
            val title = backStackEntry.arguments?.getString("title") ?: ""
            VideoPlayerScreen(
                videoUrl = url,
                title = title,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
