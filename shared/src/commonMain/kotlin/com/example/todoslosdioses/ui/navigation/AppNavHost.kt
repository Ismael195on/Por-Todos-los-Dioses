package com.example.todoslosdioses.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todoslosdioses.ui.screens.dios.editarAtributos.EditarAtributosDiosScreen
import com.example.todoslosdioses.ui.screens.listaHumanos.HumanosListScreen
import com.example.todoslosdioses.ui.screens.humano.pruebas.PruebasPendientesScreen
import com.example.todoslosdioses.ui.screens.login.LoginScreen
import com.example.todoslosdioses.ui.screens.main.MainScreen
import com.example.todoslosdioses.ui.screens.purebas.create.CreatePruebasScreen
import com.example.todoslosdioses.ui.screens.registro.RegistroScreen

object Destinations {
    const val REGISTRO = "registro"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PRUEBAS_PENDIENTES = "pruebasPendientes"
    const val HUMANOS_LIST = "humanosList"
    const val DIOS_ATRIBUTOS = "diosAtributos"
    const val CREAR_PRUEBA = "crearPrueba"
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
                onVerHumanosClick = { navController.navigate(Destinations.HUMANOS_LIST) },
                onVerPruebasClick = { navController.navigate(Destinations.PRUEBAS_PENDIENTES) },
                onVerAtributosClick = { navController.navigate(Destinations.DIOS_ATRIBUTOS) },
                onCrearPruebaClick = { navController.navigate(Destinations.CREAR_PRUEBA)}
            )
        }
        composable(Destinations.PRUEBAS_PENDIENTES) {
            PruebasPendientesScreen(
                onPruebaClick = { pruebaId ->  },
                onVolverClick = { navController.popBackStack() }
            )
        }
        composable(Destinations.HUMANOS_LIST) {
            HumanosListScreen(
                onVolverClick = { navController.popBackStack() }
            )
        }
        composable(Destinations.DIOS_ATRIBUTOS) {
            EditarAtributosDiosScreen(
                onVolverClick = { navController.popBackStack() }
            )
        }
        composable(Destinations.CREAR_PRUEBA) {
            CreatePruebasScreen(
                onVolverClick = { navController.popBackStack() }
            )
        }
    }
}
