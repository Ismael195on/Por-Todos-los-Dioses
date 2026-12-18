package com.example.todoslosdioses.ui.screens.listaHumanos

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.model.user.characters.Humano

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HumanosListScreen(
    onVolverClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HumanosListViewModel = viewModel { HumanosListViewModel() }
) {
    val humanos by viewModel.humanos.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarHumanos()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text("Humanos protegidos") },
                actions = {
                    TextButton(onClick = onVolverClick) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                    HumanosList(humanos = humanos)
                }
            }
        }
    }
}

@Composable
private fun HumanosList(humanos: List<Humano>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = humanos,
            key = { it.id }
        ) { humano ->
            HumanoItem(humano = humano)
        }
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
                text = if (humano.estaVivo) "Estado: Vivo" else "Estado: Muerto",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
