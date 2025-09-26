package com.example.animeapp

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavGraph(authVm: AuthViewModel, animeVm: AnimeViewModel) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = if (authVm.user.value == null) "login" else "anime_list") {
        composable("login") {
            LoginScreen(authVm, onLoginSuccess = { navController.navigate("anime_list") }, onNavigateRegister = { navController.navigate("register") })
        }
        composable("register") {
            RegisterScreen(authVm, onRegisterSuccess = { navController.navigate("anime_list") })
        }
        composable("anime_list") {
            AnimeListScreen(animeVm, onOpenDetail = { anime ->
                navController.navigate("detail/${anime.id}")
            }, onLogout = {
                authVm.logout()
                navController.navigate("login") { popUpTo("anime_list") { inclusive = true } }
            })
        }
        composable("detail/{animeId}") { backStackEntry ->
            val animeId = backStackEntry.arguments?.getString("animeId") ?: ""
            val anime = animeVm.animes.value.find { it.id == animeId }
            anime?.let { AnimeDetailScreen(anime = it, vm = animeVm) }
        }
    }
}
