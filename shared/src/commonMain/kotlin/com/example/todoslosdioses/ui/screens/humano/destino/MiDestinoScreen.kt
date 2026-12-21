package com.example.todoslosdioses.ui.screens.humano.destino

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.ui.util.texto
import kotlin.math.roundToInt

@Composable
fun MiDestinoScreen(
    destinoViewModel: MiDestinoViewModel = viewModel { MiDestinoViewModel() }
) {
    val humano by destinoViewModel.humano.collectAsState()
    val isLoading by destinoViewModel.isLoading.collectAsState()
    val error by destinoViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        destinoViewModel.cargarHumano()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Mi destino",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp)
        )
        val humanoActual = humano
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            error != null -> {
                Text(text = error ?: "", color = MaterialTheme.colorScheme.error)
                Button(onClick = { destinoViewModel.cargarHumano() }) {
                    Text("Reintentar")
                }
            }

            humanoActual != null -> {
                DestinoCard(humanoActual.destinoNeto)

                Text(
                    text = "Mis características",
                    style = MaterialTheme.typography.titleMedium
                )

                //toEntries() ya existe en Caracteristicas: devuelve (atributo, valor) de los 5
                humanoActual.caracteristicas.toEntries().forEach { (atributo, valor) ->
                    CaracteristicaBarra(atributo, valor)
                }
            }
        }
    }
}

@Composable
private fun DestinoCard(destino: Double) {
    val signo = if (destino > 0) "+" else ""
    //Cambia el color del numero destino
    val color = if (destino >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Tu destino", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "$signo${destino.roundToInt()}",
                style = MaterialTheme.typography.displayMedium,
                color = color
            )
            Text(
                text = "Cuanto más alto, más cerca de los Campos Elíseos",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun CaracteristicaBarra(atributo: Atributo, valor: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(atributo.texto())
            Text("$valor / 5")
        }
        //La barra va de 0 a 1, por eso divido entre 5
        //Esto si que viene de la IA, no tenia ni idea y se lo pedi
        LinearProgressIndicator(
            progress = { valor / 5f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}