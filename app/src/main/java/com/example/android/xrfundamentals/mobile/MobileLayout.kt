@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.android.xrfundamentals.mobile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.android.xrfundamentals.R
import com.example.android.xrfundamentals.videos.VideosViewModel


@Composable
fun MobileLayout() {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val videosViewModel: VideosViewModel = viewModel()
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }, scrollBehavior = scrollBehavior) }
    ) { paddingValues ->
        // NavHost prend tout l'espace disponible
        AppNavHost(
            videosUiState = videosViewModel.videoUiState,
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )
    }
}
