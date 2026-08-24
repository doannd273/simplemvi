package com.example.simplemvi.presentation

data class MainUiContract(
    val currentRoute: String = "home"
)

sealed interface MainUiEvent {
    data class NavigateTo(val route: String): MainUiEvent
}