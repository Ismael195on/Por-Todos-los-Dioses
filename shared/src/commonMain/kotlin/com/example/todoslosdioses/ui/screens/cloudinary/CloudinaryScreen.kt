package com.example.todoslosdioses.ui.screens.cloudinary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

@Composable
fun CloudinaryScreen(
    modifier: Modifier = Modifier,
    viewModel: CloudinaryViewModel = viewModel { CloudinaryViewModel() },
    onPickFromGallery: () -> Unit,
    onPickFromCamera: (() -> Unit)? = null
) {
    val selectedImageBytes by viewModel.selectedImageBytes.collectAsState()
    val remoteImageUrl by viewModel.remoteImageUrl.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarFotoActual()
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Editar foto de perfil",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(modifier = Modifier.height(16.dp))

        if (onPickFromCamera != null) {
            Button(onClick = onPickFromCamera, modifier = Modifier.fillMaxWidth()) {
                Text("Tomar foto")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(onClick = onPickFromGallery, modifier = Modifier.fillMaxWidth()) {
            Text("Cargar imagen")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.uploadSelectedImage() }, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar")
        }

        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = statusMessage ?: "")
        }
    }
}