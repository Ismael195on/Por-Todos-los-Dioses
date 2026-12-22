package com.example.todoslosdioses.ui.screens.humano.muerto

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.todoslosdioses.ui.screens.humano.destino.CaracteristicaBarra
import com.example.todoslosdioses.ui.util.texto
import kotlin.math.roundToInt

@Composable
fun ResumenVidaScreen(
    resumenViewModel: ResumenVidaViewModel = viewModel { ResumenVidaViewModel() }
) {
    val resumen by resumenViewModel.resumen.collectAsState()
    val isLoading by resumenViewModel.isLoading.collectAsState()
    val error by resumenViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        resumenViewModel.cargarResumen()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val resumenActual = resumen
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            error != null -> {
                Text(text = error ?: "", color = MaterialTheme.colorScheme.error)
                Button(onClick = { resumenViewModel.cargarResumen() }) {
                    Text("Reintentar")
                }
            }

            resumenActual != null -> {
                val humano = resumenActual.humano

                Text(
                    text = "${humano.name}, has muerto",
                    style = MaterialTheme.typography.headlineMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FotoConNombre(humano.fotoUrl, humano.name)
                    FotoConNombre(resumenActual.fotoDios, "Tu dios: ${resumenActual.nombreDios}")
                }

                DestinoFinalCard(resumenActual.alEliseo)

                Text("Resumen de tu vida", style = MaterialTheme.typography.titleMedium)
                Text("Fecha de la muerte: ${humano.fechaMuerte?.texto() ?: "Desconocida"}")
                Text("Destino final: ${humano.destinoNeto.roundToInt()}")

                humano.caracteristicas.toEntries().forEach { (atributo, valor) ->
                    CaracteristicaBarra(atributo, valor)
                }
            }
        }
    }
}

@Composable
private fun FotoConNombre(fotoUrl: String, nombre: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (fotoUrl.isNotBlank()) {
            AsyncImage(
                model = fotoUrl,
                contentDescription = "Foto de $nombre",
                modifier = Modifier.size(120.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            //Sin foto: un hueco del mismo tamaño
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("Sin foto")
            }
        }
        Text(nombre)
    }
}

@Composable
private fun DestinoFinalCard(alEliseo: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (alEliseo) "Campos Elíseos" else "Tártaro",
                style = MaterialTheme.typography.displaySmall,
                color = if (alEliseo) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
            Text(
                if (alEliseo) "Vivirás eternamente rodeado de ninfas y efebos"
                else "Mejor no te contamos lo que te espera"
            )
        }
    }
}