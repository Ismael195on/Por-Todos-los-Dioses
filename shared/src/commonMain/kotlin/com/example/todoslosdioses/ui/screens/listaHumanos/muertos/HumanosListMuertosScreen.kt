package com.example.todoslosdioses.ui.screens.listaHumanos.muertos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.ui.util.texto
import java.util.Date

@Composable
fun HumanosListMuertosScreen(
    modifier: Modifier = Modifier,
    viewModel: HumanosListMuertosViewModel = viewModel { HumanosListMuertosViewModel() }
) {
    val humanos by viewModel.humanos.collectAsState()
    val ordenFechaMuerte by viewModel.ordenFechaMuerte.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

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
                    ordenFechaMuerte = ordenFechaMuerte,
                    onCambiarOrden = { viewModel.cambiarOrdenFechaMuerte() },
                    onSeleccionarOrden = { viewModel.establecerOrdenFechaMuerte(it) }
                )
            }
        }
    }
}

@Composable
private fun HumanosList(
    humanos: List<Humano>,
    ordenFechaMuerte: OrdenFechaMuerte,
    onCambiarOrden: () -> Unit,
    onSeleccionarOrden: (OrdenFechaMuerte) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Humanos fallecidos",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            )
        }

        item {
            BarraOrdenFechaMuerte(
                ordenActual = ordenFechaMuerte,
                onCambiarOrden = onCambiarOrden,
                onSeleccionarOrden = onSeleccionarOrden
            )
        }

        items(
            items = humanos,
            key = { it.id }
        ) { humano ->
            HumanoItem(humano = humano)
        }
    }
}

@Composable
private fun BarraOrdenFechaMuerte(
    ordenActual: OrdenFechaMuerte,
    onCambiarOrden: () -> Unit,
    onSeleccionarOrden: (OrdenFechaMuerte) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = ordenActual == OrdenFechaMuerte.ASCENDENTE,
            onClick = { onSeleccionarOrden(OrdenFechaMuerte.ASCENDENTE) },
            label = { Text("Ascendente") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )

        FilterChip(
            selected = ordenActual == OrdenFechaMuerte.DESCENDENTE,
            onClick = { onSeleccionarOrden(OrdenFechaMuerte.DESCENDENTE) },
            label = { Text("Descendente") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
    }
}

@Composable
private fun HumanoItem(humano: Humano) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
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
                text = "Fecha de fallecimiento: ${humano.fechaMuerte?.texto() ?: "Desconocida"}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
