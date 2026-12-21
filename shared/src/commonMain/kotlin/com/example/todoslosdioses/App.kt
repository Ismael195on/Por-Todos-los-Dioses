package com.example.todoslosdioses

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import com.example.todoslosdioses.ui.theme.TodosLosDiosesTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todoslosdioses.ui.navigation.AppNavHost
import com.example.todoslosdioses.ui.navigation.Destinations
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryViewModel
import com.example.todoslosdioses.ui.screens.helpers.Sesion

@Composable
fun App(
    onExit: () -> Unit = {},
    cloudinaryViewModel: CloudinaryViewModel? = null,
    onPickFromGallery: () -> Unit = {},
    onPickFromCamera: (() -> Unit)? = null,
    topBar: @Composable (
        onVerAtributosClick: () -> Unit,
        onVerDestinoClick: () -> Unit,
        onVerHumanosClick: () -> Unit,
        onVerPruebasClick: () -> Unit,
        onAsignarPruebaClick: () -> Unit, // p4
        onCrearPruebaClick: () -> Unit,
        onEditarFotoPerfilClick: () -> Unit,
        onCerrarSesion: () -> Unit,
        onExit: () -> Unit,
        onVolverClick: (() -> Unit)?
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> }
) {
    val navController = rememberNavController()

    //Para saber cual es mi ubicación actual, esto si que se lo pedi a la IA
    //pero como le pedi el como saber mi ubi actual
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    TodosLosDiosesTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                topBar(
                    { navController.navigate(Destinations.DIOS_ATRIBUTOS) },
                    { navController.navigate (Destinations.MI_DESTINO)},
                    { navController.navigate(Destinations.HUMANOS_LIST) },
                    { navController.navigate(Destinations.PRUEBAS_PENDIENTES) },
                    { navController.navigate(Destinations.ASIGNAR_PRUEBA) },
                    { navController.navigate(Destinations.CREAR_PRUEBA)},
                    { navController.navigate(Destinations.CLOUDINARY) },
                    {
                        Sesion.usuarioActual = null
                        navController.navigate(Destinations.REGISTRO)

                    },
                    onExit,
                    //Si la pantalla actual es main, no se pone el volver pq no tiene sentido
                    if (rutaActual == Destinations.MAIN) {
                        null
                    } else {
                        { navController.navigate(Destinations.MAIN) }
                    }
                )
            }
        ) { innerPadding ->
            AppNavHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
                cloudinaryViewModel = cloudinaryViewModel,
                onPickFromGallery = onPickFromGallery,
                onPickFromCamera = onPickFromCamera
            )
        }
    }
}