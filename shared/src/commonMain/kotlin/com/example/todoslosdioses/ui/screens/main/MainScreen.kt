package com.example.todoslosdioses.ui.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.ui.screens.helpers.Sesion

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel { MainViewModel() },
    onCambiarPassClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState,
    onVerPruebas: () -> Unit,
    onMatarClick: () -> Unit
) {
    val usuario = Sesion.usuarioActual

    val selectedImageBytes by viewModel.selectedImageBytes.collectAsState()
    val remoteImageUrl by viewModel.remoteImageUrl.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val diosProtector by viewModel.diosProtector.collectAsState()
    val numPendientes by viewModel.numPendientes.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarDatos()
    }

    //Lo meto en otro Launched porque probando tardaba en cargar la pantalla, pregunte a la IA y es que hasta que no carga el repositorio no carga
    //Me recomendo meterlo en otro LaunchedEffect para que se carge en paralelo y no atrase toda la pantalla
    LaunchedEffect(numPendientes) {
        if (numPendientes > 0 && !Sesion.avisoPendientes) {
            Sesion.avisoPendientes = true

            val mensaje = if (numPendientes == 1) {
                "Tienes 1 prueba pendiente"
            } else {
                "Tienes $numPendientes pruebas pendientes"
            }

            val resultado = snackbarHostState.showSnackbar(
                message = mensaje,
                actionLabel = "Ver",
                duration = SnackbarDuration.Long
            )
            if (resultado == SnackbarResult.ActionPerformed) {
                onVerPruebas()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        //comprobamos que usuario no sea nulo
        //porque al cerrar sesion crashea al poner el usuario a null
        //y pedir el nombre

        if (usuario != null) {

            Column(
                verticalArrangement = Arrangement.SpaceAround
            ) {
                Text(
                    text = "Usa el menú para acceder a las opciones disponibles.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row() {
                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            selectedImageBytes != null -> {
                                AsyncImage(
                                    model = selectedImageBytes,
                                    contentDescription = "Imagen seleccionada",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            remoteImageUrl != null -> {
                                AsyncImage(
                                    model = remoteImageUrl,
                                    contentDescription = "Imagen remota de Cloudinary",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            else -> {
                                Text("No hay imagen seleccionada")
                            }
                        }

                        if (isUploading) {
                            CircularProgressIndicator()
                        }
                    }

                    Column(
                        modifier = Modifier.padding(start = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Bienvenid@ ${usuario.name}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (usuario.rol != RolTipo.DIOS) {
                            Spacer(modifier = Modifier.height(16.dp))

                            val nombreDios = diosProtector?.name ?: "Sin dios protector"
                            Text("Tu Dios protector: $nombreDios")

                            val fotoDios = diosProtector?.fotoUrl
                            if (!fotoDios.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = fotoDios,
                                    contentDescription = "Foto del dios protector",
                                    modifier = Modifier.size(120.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = onCambiarPassClick) {
                            Text("Cambiar contraseña")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Column() {
                            if (usuario.rol == RolTipo.DIOS && usuario.name.contains("Hades")) {
                                Button(
                                    onClick = onMatarClick
                                ) {
                                    Text("Matar humano(s)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
