package com.example.playstats.screens

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home")          { HomeScreen(navController = navController) }
        composable("jugadores")     { JugadoresScreen() }
        composable("equipos")       { EquiposScreen() }
        composable("partidos")      { PartidosScreen() }
        composable("entrenadores")  { EntrenadoresScreen() }
        composable("estadisticas")  { EstadisticasScreen() }
    }
}