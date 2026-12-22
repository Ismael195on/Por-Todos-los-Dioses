package com.example.todoslosdioses

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.todoslosdioses.data.AndroidContextHolder
import com.example.todoslosdioses.data.initFirebase
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryViewModel
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import com.example.todoslosdioses.model.user.characters.Humano

class MainActivity : ComponentActivity() {
    private val cloudinaryViewModel: CloudinaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        AndroidContextHolder.appContext = applicationContext
        initFirebase()

        setContent {
            AndroidApp(cloudinaryViewModel = cloudinaryViewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndroidApp(
    cloudinaryViewModel: CloudinaryViewModel,
    onExit: () -> Unit = {}
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var onVerAtributosClick by remember { mutableStateOf({}) }
    var onVerHumanosClick by remember { mutableStateOf({}) }
    var onVerFalleciodsClick by remember { mutableStateOf({}) }
    var onVerParametrosClick by remember { mutableStateOf({}) }
    var onVerPruebasClick by remember { mutableStateOf({}) }
    var onVerDestinoClick by remember { mutableStateOf({}) }
    var onCrearPruebaClick by remember { mutableStateOf({}) }
    var onAsignarPruebaClick by remember { mutableStateOf({}) }
    var onEditarFotoPerfilClick by remember { mutableStateOf({}) }
    var onCambiarPassClick by remember { mutableStateOf({}) }
    var onCerrarSesion by remember { mutableStateOf({}) }


    val usuario = Sesion.usuarioActual
    val esDios = usuario?.rol == RolTipo.DIOS
    val esHumano = usuario is Humano && usuario.estaVivo
    val estaMuerto = usuario is Humano && !usuario.estaVivo

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) {
                cloudinaryViewModel.onImageSelected(bytes)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            cloudinaryViewModel.onImageSelected(stream.toByteArray())
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        }
    }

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
                            label = { Text("Ver humanos fallecidos") },
                            selected = false,
                            onClick = {
                                onVerFalleciodsClick()
                                scope.launch { drawerState.close() }
                            }
                        )
                        NavigationDrawerItem(
                            label = { Text("Ver parámetros") },
                            selected = false,
                            onClick = {
                                onVerParametrosClick()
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
                        if (!estaMuerto) {
                            NavigationDrawerItem(
                                label = { Text("Editar foto de perfil") },
                                selected = false,
                                onClick = {
                                    onEditarFotoPerfilClick()
                                    scope.launch { drawerState.close() }
                                }
                            )
                            NavigationDrawerItem(
                                label = { Text("Cambiar contraseña") },
                                selected = false,
                                onClick = {
                                    onCambiarPassClick()
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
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
            cloudinaryViewModel = cloudinaryViewModel,
            onPickFromGallery = { galleryLauncher.launch("image/*") },
            onPickFromCamera = {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    cameraLauncher.launch(null)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            topBar = { actions ->
                onVerAtributosClick = actions.onVerAtributosClick
                onVerHumanosClick = actions.onVerHumanosClick
                onVerFalleciodsClick = actions.onVerFalleciodsClick
                onVerParametrosClick = actions.onVerParametrosClick
                onVerDestinoClick = actions.onVerDestinoClick
                onVerPruebasClick = actions.onVerPruebasClick
                onAsignarPruebaClick = actions.onAsignarPruebaClick
                onCrearPruebaClick = actions.onCrearPruebaClick
                onEditarFotoPerfilClick = actions.onEditarFotoPerfilClick
                onCambiarPassClick = actions.onCambiarPassClick
                onCerrarSesion = actions.onCerrarSesion

                if (usuario != null) {
                    TopAppBar(
                        title = { Text("Todos los dioses") },
                        navigationIcon = {
                            TextButton(onClick = { scope.launch { drawerState.open() } }) {
                                Text("☰")
                            }
                        },
                        actions = {
                            actions.onVolverClick?.let { onVolver ->
                                TextButton(onClick = onVolver) {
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

