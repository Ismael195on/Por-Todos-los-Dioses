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
import com.example.todoslosdioses.model.user.characters.Humano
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
                cloudinaryViewModel = cloudinaryViewModel,
                onPickFromGallery = {
                    pickImageFile()?.let { file ->
                        cloudinaryViewModel.onImageSelected(file.readBytes())
                    }
                },
                onPickFromCamera = null,
                topBar = { actions -> if (Sesion.usuarioActual != null) TopBarDesktop(actions = actions) }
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
    actions: TopBarActions
) {
    val usuario = Sesion.usuarioActual
    val esDios = usuario?.rol == RolTipo.DIOS
    val esHumano = usuario is Humano && usuario.estaVivo
    val estaMuerto = usuario is Humano && !usuario.estaVivo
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
            if (!estaMuerto) {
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
                                    actions.onVerAtributosClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ver humanos protegidos") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onVerHumanosClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ver humanos fallecidos") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onVerFalleciodsClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ver parámetros") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onVerParametrosClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Crear Prueba") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onCrearPruebaClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Asignar Prueba") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onAsignarPruebaClick()
                                }
                            )
                        }

                        if (esHumano) {
                            DropdownMenuItem(
                                text = { Text("Mis pruebas pendientes") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onVerPruebasClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Mi destino") },
                                onClick = {
                                    accionesAbierto = false
                                    actions.onVerDestinoClick()
                                }
                            )
                        }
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
                    if (!estaMuerto) {
                        DropdownMenuItem(
                            text = { Text("Editar foto de perfil") },
                            onClick = {
                                opcionesAbierto = false
                                actions.onEditarFotoPerfilClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Cambiar contraseña") },
                            onClick = {
                                opcionesAbierto = false
                                actions.onCambiarPassClick()
                            }
                        )
                    }

                    DropdownMenuItem(
                        text = { Text("Cerrar sesión") },
                        onClick = {
                            opcionesAbierto = false
                            actions.onCerrarSesion()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Salir") },
                        onClick = {
                            opcionesAbierto = false
                            actions.onExit()
                        }
                    )
                }
            }
            val onVolverClick = actions.onVolverClick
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

