package com.example.audioplayer2.navigation

sealed class Screen(val route: String) {
    object Library : Screen("library")
    object Player : Screen("player")
}
