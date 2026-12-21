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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
    val modoSeleccion by viewModel.modoSeleccion.collectAsState()
    val seleccionadas by viewModel.seleccionadas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarPruebas()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (modoSeleccion) {
                        "Seleccionadas: ${seleccionadas.size}"
                    } else {
                        "Pruebas sin asignar"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                if (modoSeleccion && seleccionadas.isNotEmpty()) {
                    Button(
                        onClick = { viewModel.asignarSeleccionadas() }
                    ) {
                        Text("Asignar")
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.alternarModoSeleccion() }
                ) {
                    Text(if (modoSeleccion) "Cancelar" else "Seleccionar")
                }
            }
        }

        when {
            isLoading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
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
                val estaSeleccionada = prueba.id in seleccionadas
                PruebaCard(
                    prueba = prueba,
                    modoSeleccion = modoSeleccion,
                    seleccionada = estaSeleccionada,
                    onToggleSeleccion = { viewModel.toggleSeleccion(prueba.id) },
                    onAsignar = { asignacion, pruebaId ->
                        viewModel.asignarPruebas(asignacion, pruebaId)
                    }
                )
            }
        }
    }
}

@Composable
private fun PruebaCard(
    prueba: PruebaBase,
    modoSeleccion: Boolean,
    seleccionada: Boolean,
    onToggleSeleccion: () -> Unit,
    onAsignar: (Asignacion, String) -> Unit
) {
    val sePuedeResolver = prueba is PruebaPuntual
    val asignacion = Asignacion()

    Card(
        onClick = {
            if (sePuedeResolver && modoSeleccion) {
                onToggleSeleccion()
            }
        },
        enabled = sePuedeResolver && modoSeleccion,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (modoSeleccion && sePuedeResolver) {
                Checkbox(
                    checked = seleccionada,
                    onCheckedChange = { onToggleSeleccion() }
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                    onClick = {}
                ) {
                    Text("Próximamente")
                }
            } else if (!modoSeleccion) {
                Button(
                    onClick = { onAsignar(asignacion, prueba.id) }
                ) {
                    Text("Asignar")
                }
            }
        }
    }
}
