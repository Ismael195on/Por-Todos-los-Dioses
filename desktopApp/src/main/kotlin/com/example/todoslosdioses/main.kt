package com.example.todoslosdioses

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.todoslosdioses.data.initFirebase
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryViewModel
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter

fun main() {
    initFirebase()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Todos los dioses"
        ) {
            val usuario = Sesion.usuarioActual
            val cloudinaryViewModel = remember { CloudinaryViewModel() }

            App(
                onExit = ::exitApplication,
                topBar = { onVerAtributosClick, onVerHumanosClick, onVerDestinoClick, onVerPruebasClick, onAsignarPruebaClick, onCrearPruebaClick, onEditarFotoPerfilClick, onCerrarSesion, onExit, onVolverClick ->

                  onPickFromCamera = null,
                      if (usuario != null) {
                        cloudinaryViewModel = cloudinaryViewModel,
                        onPickFromGallery = {
                            pickImageFile()?.let { file ->
                                cloudinaryViewModel.onImageSelected(file.readBytes())
                            }
                        TopBarDesktop(
                            onVerAtributosClick = onVerAtributosClick,
                            onVerHumanosClick = onVerHumanosClick,
                            onVerDestinoClick = onVerDestinoClick,
                            onVerPruebasClick = onVerPruebasClick,
                            onAsignarPruebaClick = onAsignarPruebaClick,
                            onCrearPruebaClick = onCrearPruebaClick,
                            onCerrarSesion = onCerrarSesion,
                            onEditarFotoPerfilClick = onEditarFotoPerfilClick,
                            onSalir = onExit,
                            onVolverClick = onVolverClick
                        )
                    }
                }
            )
        }
    }
}

private fun pickImageFile(): File? {
    val dialog = FileDialog(null as Frame?, "Selecciona una imagen", FileDialog.LOAD)
    dialog.filenameFilter = FilenameFilter { _, name ->
        val lower = name.lowercase()
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".png") || lower.endsWith(".webp") ||
            lower.endsWith(".gif")
    }
    dialog.isVisible = true
    val fileName = dialog.file ?: return null
    val dir = dialog.directory ?: return null
    return File(dir, fileName)
}

@Composable
private fun TopBarDesktop(
    onVerAtributosClick: () -> Unit,
    onVerHumanosClick: () -> Unit,
    onVerPruebasClick: () -> Unit,
    onVerDestinoClick: () -> Unit,
    onCrearPruebaClick: () -> Unit,
    onAsignarPruebaClick: () -> Unit,
    onEditarFotoPerfilClick: () -> Unit,
    onCerrarSesion: () -> Unit,
    onSalir: () -> Unit,
    onVolverClick: (() -> Unit)?
) {
    val usuario = Sesion.usuarioActual
    val esDios = usuario?.rol == RolTipo.DIOS
    val esHumano = usuario?.rol == RolTipo.HUMANO
    var accionesAbierto by remember { mutableStateOf(false) }
    var opcionesAbierto by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Todos los dioses",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(20.dp))
            Text(text = "|", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(8.dp))

            Box {
                TextButton(onClick = { accionesAbierto = true }) {
                    Text("Acciones ▾")
                }
                DropdownMenu(
                    expanded = accionesAbierto,
                    onDismissRequest = { accionesAbierto = false }
                ) {
                    if (esDios) {
                        DropdownMenuItem(
                            text = { Text("Ver mis atributos") },
                            onClick = {
                                accionesAbierto = false
                                onVerAtributosClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Ver humanos protegidos") },
                            onClick = {
                                accionesAbierto = false
                                onVerHumanosClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Crear Prueba") },
                            onClick = {
                                accionesAbierto = false
                                onCrearPruebaClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Asignar Prueba") },
                            onClick = {
                                accionesAbierto = false
                                onAsignarPruebaClick()
                            }
                        )
                    }

                    if (esHumano) {
                        DropdownMenuItem(
                            text = { Text("Mis pruebas pendientes") },
                            onClick = {
                                accionesAbierto = false
                                onVerPruebasClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Mi destino") },
                            onClick = {
                                accionesAbierto = false
                                onVerDestinoClick()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box {
                TextButton(onClick = { opcionesAbierto = true }) {
                    Text("Opciones ▾")
                }
                DropdownMenu(
                    expanded = opcionesAbierto,
                    onDismissRequest = { opcionesAbierto = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar foto de perfil") },
                        onClick = {
                            opcionesAbierto = false
                            onEditarFotoPerfilClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Cerrar sesión") },
                        onClick = {
                            opcionesAbierto = false
                            onCerrarSesion()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Salir") },
                        onClick = {
                            opcionesAbierto = false
                            onSalir()
                        }
                    )
                }
            }

            if (onVolverClick != null) {
                TextButton(onClick = onVolverClick) {
                    Text("Volver")
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

        }
        HorizontalDivider()
    }
}
