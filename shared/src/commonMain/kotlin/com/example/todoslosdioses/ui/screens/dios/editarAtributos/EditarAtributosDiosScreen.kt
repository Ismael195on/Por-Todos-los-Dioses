package com.example.todoslosdioses.ui.screens.dios.editarAtributos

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.model.user.Caracteristicas
import com.example.todoslosdioses.model.Atributo

@Composable
fun EditarAtributosDiosScreen(
    onVolverClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditarAtributosDiosViewModel = viewModel{ EditarAtributosDiosViewModel() }
) {
    val caracteristicas by viewModel.caracteristicas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarAtributos()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text("Editar Atributos") },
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
                        Button(onClick = { viewModel.cargarAtributos() }) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    CaracteristicasList(
                        caracteristicas,
                        onCambiarValor = { atributo, nuevoValor ->
                            viewModel.updateAtributo(atributo, nuevoValor)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CaracteristicasList(
    caracteristicas: Caracteristicas,
    onCambiarValor: (Atributo, Int) -> Unit,
    modifier: Modifier = Modifier,
    minValor: Int = 1,
    maxValor: Int = 10
) {
    val entries = remember(caracteristicas) { caracteristicas.toEntries() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = entries,
            key = { (atributo, _) -> atributo.name }
        ) { (atributo, valor) ->
            AtributoItem(
                atributo = atributo,
                valor = valor,
                onIncrement = {
                    if (valor < maxValor) onCambiarValor(atributo, valor + 1)
                },
                onDecrement = {
                    if (valor > minValor) onCambiarValor(atributo, valor - 1)
                }
            )
        }
    }
}

@Composable
private fun AtributoItem(
    atributo: Atributo,
    valor: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = atributo.name,
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = onDecrement) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Reducir ${atributo.firestoreValue}"
                    )
                }

                Text(
                    text = valor.toString(),
                    style = MaterialTheme.typography.titleMedium
                )

                IconButton(onClick = onIncrement) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Aumentar ${atributo.firestoreValue}"
                    )
                }
            }
        }
    }
}
