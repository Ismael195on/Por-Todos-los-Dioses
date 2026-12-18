package com.example.todoslosdioses.ui.screens.humano.pruebas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.example.todoslosdioses.model.prueba.PruebaConAtributo
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.ui.util.texto

@Composable
fun PruebasPendientesScreen(
    onPruebaClick: (String) -> Unit,
    pruebasViewModel: PruebasPendientesViewModel = viewModel { PruebasPendientesViewModel() }
) {
    val pruebas by pruebasViewModel.pruebas.collectAsState()
    val isLoading by pruebasViewModel.isLoading.collectAsState()
    val error by pruebasViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        pruebasViewModel.cargarPruebas()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Pruebas pendientes",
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
                    Button(onClick = { pruebasViewModel.cargarPruebas() }) {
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
                    onClick = { onPruebaClick(prueba.id) }
                )
            }
        }
    }
}

@Composable
private fun PruebaCard(
    prueba: PruebaBase,
    onClick: () -> Unit
) {
    val sePuedeResolver = prueba is PruebaPuntual

    Card(
        onClick = onClick,
        enabled = sePuedeResolver,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = prueba.tipo.texto(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = prueba.descripcionOrPregunta,
                style = MaterialTheme.typography.titleMedium
            )
            if (prueba is PruebaConAtributo) {
                Text("Atributo: ${prueba.atributo.texto()}")
            }
            Text("Si aciertas: ${prueba.destinoAcierto}  ·  Si fallas: ${prueba.destinoFallo}")
            if (!sePuedeResolver) {
                Text(
                    text = "Próximamente",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
