package com.example.simplemvi.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.simplemvi.presentation.home.HomeScreen
import com.example.simplemvi.presentation.home.HomeViewModel
import com.example.simplemvi.presentation.setting.SettingsScreen
import com.example.simplemvi.presentation.setting.SettingsViewModel
import kotlinx.serialization.Serializable

sealed interface Screen {
    @kotlinx.serialization.Serializable
    data object Home : Screen

    @Serializable
    data object Settings : Screen
}

@Composable
fun AppNavigationHost(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home, // Truyền Object làm điểm bắt đầu
        modifier = modifier
    ) {
        // Định nghĩa route bằng class/object kiểu Screen.Home
        composable<Screen.Home> {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(viewModel = viewModel)
        }

        // Định nghĩa route bằng class/object kiểu Screen.Settings
        composable<Screen.Settings> {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(viewModel = viewModel)
        }
    }
}