package com.example.todoslosdioses.ui.screens.dios.matar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.model.user.characters.Humano

@Composable
fun MatarScreen(
    modifier: Modifier = Modifier,
    viewModel: MatarViewModel = viewModel { MatarViewModel() }
) {
    val humanos by viewModel.humanos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var cantidadTexto by remember { mutableStateOf("1") }
    val cantidadAleatoria = cantidadTexto.toIntOrNull()?.coerceAtLeast(1)

    LaunchedEffect(Unit) {
        viewModel.cargarHumanos()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator()
            }

            error != null -> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.cargarHumanos() }) {
                        Text("Reintentar")
                    }
                }
            }

            humanos.isEmpty() -> {
                Text(
                    text = "No tienes humanos protegidos",
                    modifier = Modifier.padding(16.dp)
                )
            }

            else -> {
                HumanosList(
                    humanos = humanos,
                    cantidadTexto = cantidadTexto,
                    onCantidadChange = { nuevoTexto ->
                        // Solo permite dígitos para simular un numberField limpio
                        if (nuevoTexto.isEmpty() || nuevoTexto.all { it.isDigit() }) {
                            cantidadTexto = nuevoTexto
                        }
                    },
                    onMatarAleatorios = {
                        val cantidad = cantidadAleatoria ?: return@HumanosList
                        viewModel.matarAleatorios(cantidad)
                    },
                    onMatarHumano = { humano ->
                        viewModel.matarHumano(humano.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun HumanosList(
    humanos: List<Humano>,
    cantidadTexto: String,
    onCantidadChange: (String) -> Unit,
    onMatarAleatorios: () -> Unit,
    onMatarHumano: (Humano) -> Unit
) {
    val vivosCount = humanos.count { it.estaVivo }
    val cantidadValida = cantidadTexto.toIntOrNull()?.let { it > 0 } == true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Humanos vivos",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = onCantidadChange,
                    label = { Text("Cantidad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(120.dp)
                )

                Button(
                    onClick = onMatarAleatorios,
                    enabled = cantidadValida && vivosCount > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Matar aleatorios")
                }
            }
        }

        items(
            items = humanos,
            key = { it.id }
        ) { humano ->
            HumanoItem(
                humano = humano,
                onMatar = { onMatarHumano(humano) }
            )
        }
    }
}

@Composable
private fun HumanoItem(
    humano: Humano,
    onMatar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = humano.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Verificado: ${humano.verificado}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Destino neto: ${humano.destinoNeto}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (humano.estaVivo) "Estado: Vivo" else "Estado: Muerto",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = onMatar,
                enabled = humano.estaVivo,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Matar")
            }
        }
    }
}
