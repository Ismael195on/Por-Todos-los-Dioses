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
import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual

@Composable
fun PruebasPendientesScreen(
    onPruebaClick: (PruebaBase) -> Unit,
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
                    //Desde aqui navegas a la pantalla de superar prueba
                    prueba = prueba,
                    onClick = { onPruebaClick(prueba) }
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
    //para que compile, hay que añadir conforme se desarrolle las 4 tipos de prueba
    val sePuedeResolver = prueba is PruebaPuntual || prueba is OraculoEleccion || prueba is OraculoLibre || prueba is OraculoValoracion

    Card(
        onClick = onClick,
        enabled = sePuedeResolver,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PruebaInfo(prueba)
            if (!sePuedeResolver) {
                Text(
                    text = "No soportado / con errores",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
