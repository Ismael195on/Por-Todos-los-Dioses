package com.example.todoslosdioses.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todoslosdioses.ui.screens.humano.pruebas.PruebasPendientesScreen
import com.example.todoslosdioses.ui.screens.login.LoginScreen
import com.example.todoslosdioses.ui.screens.main.MainScreen
import com.example.todoslosdioses.ui.screens.registro.RegistroScreen

object Destinations {
    const val REGISTRO = "registro"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PRUEBAS_PENDIENTES = "pruebasPendientes"

}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.REGISTRO,
        modifier = modifier
    ) {
        composable(Destinations.REGISTRO) {
            RegistroScreen(
                onIniciarSesionClick = { navController.navigate(Destinations.LOGIN) },
                onRegistroSuccess = {
                    navController.navigate(Destinations.MAIN)
                }
            )
        }
        composable(Destinations.LOGIN) {
            LoginScreen(
                onRegistroClick = { navController.popBackStack() },
                onLoginSuccess = {
                    navController.navigate(Destinations.MAIN)
                }
            )
        }
        composable(Destinations.MAIN) {
            MainScreen(
                onVerHumanosClick = { },
                onVerPruebasClick = { navController.navigate(Destinations.PRUEBAS_PENDIENTES) }
            )
        }
        composable(Destinations.PRUEBAS_PENDIENTES) {
            PruebasPendientesScreen(
                onPruebaClick = { pruebaId ->  },
                onVolverClick = {navController.popBackStack()}
            )
        }
    }
}
