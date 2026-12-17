package com.example.todoslosdioses.ui.screens.humano.pruebas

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
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PruebasPendientesScreen(
    onPruebaClick: (String) -> Unit,
    onVolverClick,
    pruebasViewModel: PruebasPendientesViewModel = viewModel { PruebasPendientesViewModel() }
) {
    val pruebas by pruebasViewModel.pruebas.collectAsState()
    val isLoading by pruebasViewModel.isLoading.collectAsState()
    val error by pruebasViewModel.error.collectAsState()

    //Se ejecuta cada vez que la pantalla entra en composición
    //(también al volver de resolver una prueba, así la lista se refresca)
    LaunchedEffect(Unit) {
        pruebasViewModel.cargarPruebas()
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text("Pruebas pendientes") },
                actions = {
                    TextButton(onClick = onVolverClick) {
                        Text("Mi destino")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
}

@Composable
private fun PruebaCard(
    prueba: PruebaBase,
    onClick: () -> Unit
) {
    //En el Sprint 1 solo se puede resolver la prueba puntual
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