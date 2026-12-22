package com.example.todoslosdioses

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import com.example.todoslosdioses.ui.theme.TodosLosDiosesTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todoslosdioses.ui.navigation.AppNavHost
import com.example.todoslosdioses.ui.navigation.Destinations
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryViewModel
import com.example.todoslosdioses.ui.screens.helpers.Sesion

data class TopBarActions(
    val onVerAtributosClick: () -> Unit = {},
    val onVerDestinoClick: () -> Unit = {},
    val onVerParametrosClick: () -> Unit = {},
    val onVerHumanosClick: () -> Unit = {},
    val onVerFalleciodsClick: () -> Unit = {},
    val onVerPruebasClick: () -> Unit = {},
    val onAsignarPruebaClick: () -> Unit = {},
    val onCrearPruebaClick: () -> Unit = {},
    val onEditarFotoPerfilClick: () -> Unit = {},
    val onCambiarPassClick: () -> Unit = {},
    val onCerrarSesion: () -> Unit = {},
    val onExit: () -> Unit = {},
    val onVolverClick: (() -> Unit)? = null
)

@Composable
fun App(
    onExit: () -> Unit = {},
    cloudinaryViewModel: CloudinaryViewModel? = null,
    onPickFromGallery: () -> Unit = {},
    onPickFromCamera: (() -> Unit)? = null,
    topBar: @Composable (TopBarActions) -> Unit = {}
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    val actions = TopBarActions(
        onVerAtributosClick = { navController.navigate(Destinations.DIOS_ATRIBUTOS) },
        onVerDestinoClick = { navController.navigate(Destinations.MI_DESTINO) },
        onVerParametrosClick = { navController.navigate(Destinations.PARAMETROS) },
        onVerHumanosClick = { navController.navigate(Destinations.HUMANOS_LIST) },
        onVerFalleciodsClick = { navController.navigate(Destinations.FALLECIDOS) },
        onVerPruebasClick = { navController.navigate(Destinations.PRUEBAS_PENDIENTES) },
        onAsignarPruebaClick = { navController.navigate(Destinations.ASIGNAR_PRUEBA) },
        onCrearPruebaClick = { navController.navigate(Destinations.CREAR_PRUEBA) },
        onEditarFotoPerfilClick = { navController.navigate(Destinations.CLOUDINARY) },
        onCambiarPassClick = { navController.navigate(Destinations.CAMBIAR_PASS) },
        onCerrarSesion = {
            Sesion.usuarioActual = null
            Sesion.emailActual = null
            cloudinaryViewModel?.limpiar()
            navController.navigate(Destinations.REGISTRO) {
                popUpTo(0) { inclusive = true }
            }
        },
        onExit = onExit,
        onVolverClick = if (rutaActual == Destinations.MAIN) null else {
            { navController.navigate(Destinations.MAIN) }
        }
    )

    TodosLosDiosesTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = { topBar(actions) },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            AppNavHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
                snackbarHostState = snackbarHostState,
                cloudinaryViewModel = cloudinaryViewModel,
                onPickFromGallery = onPickFromGallery,
                onPickFromCamera = onPickFromCamera
            )
        }
    }
}
