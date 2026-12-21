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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.model.user.UserBase
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.cloudinary.CloudinaryViewModel
import com.example.todoslosdioses.ui.screens.helpers.Sesion

@Composable
fun MainScreen(
    viewModel: CloudinaryViewModel = viewModel { CloudinaryViewModel() },
    modifier: Modifier = Modifier,
) {
    val usuario = Sesion.usuarioActual

    val selectedImageBytes by viewModel.selectedImageBytes.collectAsState()
    val remoteImageUrl by viewModel.remoteImageUrl.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    //Lo cojo como humano para poder hacer un get del id del Dios
    val humano = Sesion.usuarioActual as? Humano
    val protectorId = humano?.diosProtectorId

    var dios = getDios(diosId = protectorId.toString())

    LaunchedEffect(Unit) {
        viewModel.cargarFotoActual()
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

        if (usuario != null){

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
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

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Tu Dios protector: ")

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = { }) {
                        Text("Cambiar contraseña")
                    }
                }
            }

            //Se eliminaron todos los botones y se trasladaron
            //al ModelDrawer

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Usa el menú para acceder a las opciones disponibles.",
                style = MaterialTheme.typography.bodyMedium
            )

        }
    }
}

suspend fun getDios(diosId: String): UserBase?{

    return FirestoreUserRepository().getUser(diosId).getOrNull()

}
