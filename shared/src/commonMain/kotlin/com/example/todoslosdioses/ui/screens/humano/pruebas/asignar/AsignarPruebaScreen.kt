package com.example.todoslosdioses.ui.screens.humano.pruebas.asignar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.asignacion.Asignacion
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.ui.screens.humano.pruebas.PruebaInfo

@Composable
fun AsignarPruebaScreen(
    onVolver: () -> Unit,
    viewModel: AsignarPruebaViewModel = viewModel { AsignarPruebaViewModel() },
    modifier: Modifier = Modifier
) {
    val pruebas by viewModel.pruebas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val asignar = Asignacion()

    LaunchedEffect(Unit) {
        viewModel.cargarPruebas()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Pruebas sin asignar",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            )
        }

        when {
            isLoading -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.cargarPruebas() }) {
                        Text("Reintentar")
                    }
                }
            }
            pruebas.isEmpty() -> item {
                Text("Los dioses no te han asignado ninguna prueba")
            }

            else -> items(pruebas, key = { it.id }) { prueba ->
                PruebaCard(
                    prueba = prueba,
                    onClick = { asignacion, pruebaId -> viewModel.asignarPruebas(asignacion, pruebaId) }
                )
            }
        }
    }
}

@Composable
private fun PruebaCard(
    prueba: PruebaBase,
    onClick: (Asignacion, String) -> Unit
) {
    val sePuedeResolver = prueba is PruebaPuntual
    val asignacion = Asignacion()

    Card(
        onClick = { onClick(asignacion, prueba.id) },
        enabled = sePuedeResolver,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row() {
                Column() {
                    PruebaInfo(prueba)
                    if (!sePuedeResolver) {
                        Text(
                            text = "Próximamente",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                if (!sePuedeResolver) {
                    Button(
                        enabled = false,
                        onClick = { onClick(asignacion, prueba.id) }
                    ) {
                        Text("Próximamente")
                    }
                } else {
                    Button(
                        onClick = { onClick(asignacion, prueba.id) }
                    ) {
                        Text("Asignar")
                    }
                }
            }
        }
    }
}
