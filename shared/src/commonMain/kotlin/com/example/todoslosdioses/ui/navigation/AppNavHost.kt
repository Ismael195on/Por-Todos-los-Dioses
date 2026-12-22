package com.example.todoslosdioses.ui.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryScreen
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryViewModel
import com.example.todoslosdioses.ui.screens.dios.editarAtributos.EditarAtributosDiosScreen
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import com.example.todoslosdioses.ui.screens.humano.destino.MiDestinoScreen
import com.example.todoslosdioses.ui.screens.humano.pruebas.PruebasPendientesScreen
import com.example.todoslosdioses.ui.screens.humano.pruebas.asignar.AsignarPruebaScreen
import com.example.todoslosdioses.ui.screens.listaHumanos.HumanosListScreen
import com.example.todoslosdioses.ui.screens.login.LoginScreen
import com.example.todoslosdioses.ui.screens.main.MainScreen
import com.example.todoslosdioses.ui.screens.purebas.create.CreatePruebasScreen
import com.example.todoslosdioses.ui.screens.registro.RegistroScreen
import com.example.todoslosdioses.ui.screens.humano.resolver.ResolverPruebaScreen
import com.example.todoslosdioses.ui.screens.cambiarPass.CambiarPassScreen
import com.example.todoslosdioses.ui.screens.dios.matar.MatarScreen
import com.example.todoslosdioses.ui.screens.humano.muerto.ResumenVidaScreen
import com.example.todoslosdioses.ui.screens.listaHumanos.muertos.HumanosListMuertosScreen
import com.example.todoslosdioses.ui.screens.parametros.ParametrosScreen

object Destinations {
    const val REGISTRO = "registro"
    const val LOGIN = "login"
    const val MAIN = "main"
    const val PRUEBAS_PENDIENTES = "pruebasPendientes"
    const val HUMANOS_LIST = "humanosList"
    const val DIOS_ATRIBUTOS = "diosAtributos"
    const val CREAR_PRUEBA = "crearPrueba"
    const val RESOLVER_PRUEBA = "resolverPrueba"
    const val ASIGNAR_PRUEBA = "asignarPrueba"
    const val CLOUDINARY = "cloudinary"
    const val MI_DESTINO = "miDestino"
    const val CAMBIAR_PASS = "cambiarPass"
    const val PARAMETROS = "parametros"
    const val FALLECIDOS = "fallecidos"
    const val MATAR = "matar"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    snackbarHostState: SnackbarHostState,
    cloudinaryViewModel: CloudinaryViewModel? = null,
    onPickFromGallery: () -> Unit = {},
    onPickFromCamera: (() -> Unit)? = null)
{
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
                    Sesion.avisoPendientes = false
                    navController.navigate(Destinations.MAIN)
                }
            )
        }
        composable(Destinations.MAIN) {
            val usuario = Sesion.usuarioActual
            if (usuario is Humano && !usuario.estaVivo) {
                ResumenVidaScreen()
            } else {
                MainScreen(
                    snackbarHostState = snackbarHostState,
                    onVerPruebas = { navController.navigate(Destinations.PRUEBAS_PENDIENTES) },
                    onCambiarPassClick = { navController.navigate(Destinations.CAMBIAR_PASS) },
                    onMatarClick = { navController.navigate(Destinations.MATAR) }
                )
            }
        }
        composable(Destinations.PRUEBAS_PENDIENTES) {
            PruebasPendientesScreen(
                onPruebaClick = { prueba ->
                    Sesion.pruebaSeleccionada = prueba
                    navController.navigate(Destinations.RESOLVER_PRUEBA)}
            )
        }
        composable(Destinations.HUMANOS_LIST) {
            HumanosListScreen()
        }
        composable(Destinations.DIOS_ATRIBUTOS) {
            EditarAtributosDiosScreen()
        }
        composable(Destinations.CREAR_PRUEBA) {
            CreatePruebasScreen(
                onVolverClick = { navController.popBackStack() }
            )
        }
        composable(Destinations.RESOLVER_PRUEBA) {
            ResolverPruebaScreen(
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Destinations.ASIGNAR_PRUEBA) {
            AsignarPruebaScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Destinations.CLOUDINARY) {
            // tuve que crear el viewmodel en MainActivity.kt (androidAPP)
            //y main.kt (desktopAPP) pq asi lo hizo fernando
            //y tengo que montar este lio apra que no se cree un viewmodel cuando ya esta creado
            if (cloudinaryViewModel != null) {
                CloudinaryScreen(
                    viewModel = cloudinaryViewModel,
                    onPickFromGallery = onPickFromGallery,
                    onPickFromCamera = onPickFromCamera
                )
            } else {
                CloudinaryScreen(
                    onPickFromGallery = onPickFromGallery,
                    onPickFromCamera = onPickFromCamera
                )
            }
        }

        composable(Destinations.CAMBIAR_PASS) {
            CambiarPassScreen()
        }

        composable(Destinations.MI_DESTINO) {
            MiDestinoScreen()
        }

        composable(Destinations.PARAMETROS) {
            ParametrosScreen(
                onVolverClick = { navController.popBackStack() }
            )
        }

        composable(Destinations.FALLECIDOS) {
            HumanosListMuertosScreen()
        }

        composable(Destinations.MATAR) {
            MatarScreen()
        }
    }
}

