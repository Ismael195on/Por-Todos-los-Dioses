package com.example.todoslosdioses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoslosdioses.data.AndroidContextHolder
import com.example.todoslosdioses.data.initFirebase
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        AndroidContextHolder.appContext = applicationContext
        initFirebase()

        setContent {
            AndroidApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidApp(onExit: () -> Unit = {}) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var onVerAtributosClick by remember { mutableStateOf({}) }
    var onVerHumanosClick by remember { mutableStateOf({}) }
    var onVerPruebasClick by remember { mutableStateOf({}) }
    var onVerDestinoClick by remember { mutableStateOf({}) }
    var onCrearPruebaClick by remember { mutableStateOf({}) }
    var onAsignarPruebaClick by remember { mutableStateOf({}) }
    var onCerrarSesion by remember { mutableStateOf({}) }

    val usuario = Sesion.usuarioActual
    val esDios = usuario?.rol == RolTipo.DIOS
    val esHumano = usuario?.rol == RolTipo.HUMANO

    ModalNavigationDrawer(
        gesturesEnabled = usuario != null,
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Menú",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleLarge
                    )
                    HorizontalDivider()

                    if (esDios) {
                        NavigationDrawerItem(
                            label = { Text("Ver mis atributos") },
                            selected = false,
                            onClick = {
                                onVerAtributosClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                        NavigationDrawerItem(
                            label = { Text("Ver humanos protegidos") },
                            selected = false,
                            onClick = {
                                onVerHumanosClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                        NavigationDrawerItem(
                            label = { Text("Asignar prueba") },
                            selected = false,
                            onClick = {
                                onAsignarPruebaClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                        NavigationDrawerItem(
                            label = { Text("Crear pruebas") },
                            selected = false,
                            onClick = {
                                onCrearPruebaClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                    }

                    if (esHumano) {
                        NavigationDrawerItem(
                            label = { Text("Mis pruebas pendientes") },
                            selected = false,
                            onClick = {
                                onVerPruebasClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                        NavigationDrawerItem(
                            label = { Text("Mi destino") },
                            selected = false,
                            onClick = {
                                onVerDestinoClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                    }

                    if (usuario != null) {
                        NavigationDrawerItem(
                            label = { Text("Cerrar sesión") },
                            selected = false,
                            onClick = {
                                onCerrarSesion()
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            }
        }
    ) {
        App(
            onExit = onExit,
            topBar = { atributos, humanos, destino, pruebas, asignarPrueba, crearPrueba, cerrarSesion, _, onVolverClick ->
                onVerAtributosClick = atributos
                onVerHumanosClick = humanos
                onVerDestinoClick = destino
                onVerPruebasClick = pruebas
                onAsignarPruebaClick = asignarPrueba
                onCrearPruebaClick = crearPrueba
                onCerrarSesion = cerrarSesion

                if (usuario != null) {
                    TopAppBar(
                        title = { Text("Todos los dioses") },
                        navigationIcon = {
                            TextButton(onClick = { scope.launch { drawerState.open() } }) {
                                Text("☰")
                            }
                        },
                        actions = {
                            if (onVolverClick != null) {
                                TextButton(onClick = onVolverClick) {
                                    Text("Volver")
                                }
                            }
                        }
                    )
                }
            }
        )
    }
}

