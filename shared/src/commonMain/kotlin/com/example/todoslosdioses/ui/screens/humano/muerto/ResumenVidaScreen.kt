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
import androidx.compose.material3.CardDefaults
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
import com.example.todoslosdioses.model.user.characters.Humano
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
        Text(
            text = "Resumen de tu vida",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp)
        )

        val resumenActual = resumen
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            error != null -> {
                Text(
                    text = error ?: "",
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = { resumenViewModel.cargarResumen() }) {
                    Text("Reintentar")
                }
            }

            resumenActual != null -> {
                DestinoFinalCard(resumenActual.alEliseo)

                VidaCard(
                    humano = resumenActual.humano,
                    nombreDios = resumenActual.nombreDios,
                    fotoDios = resumenActual.fotoDios
                )

                Text(
                    text = "Tus características",
                    style = MaterialTheme.typography.titleMedium
                )

                resumenActual.humano.caracteristicas.toEntries().forEach { (atributo, valor) ->
                    CaracteristicaBarra(atributo, valor)
                }
            }
        }
    }
}

//Donde ha acabado
@Composable
private fun DestinoFinalCard(alEliseo: Boolean) {
    val colores = if (alEliseo) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    }
    val titulo = if (alEliseo) "Campos Elíseos" else "Tártaro"
    val descripcion = if (alEliseo) {
        "Vivirás eternamente rodeado de ninfas y efebos"
    } else {
        "Mejor no te contamos lo que te espera"
    }

    Card(
        colors = colores,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Has muerto. Tu destino final es",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

//Las dos fotos y los datos del humano
@Composable
private fun VidaCard(
    humano: Humano,
    nombreDios: String,
    fotoDios: String
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                FotoConNombre(
                    fotoUrl = humano.fotoUrl,
                    titulo = "Humano",
                    nombre = humano.name,
                    modifier = Modifier.weight(1f)
                )
                FotoConNombre(
                    fotoUrl = fotoDios,
                    titulo = "Dios protector",
                    nombre = nombreDios,
                    modifier = Modifier.weight(1f)
                )
            }

            FilaDato("Fecha de la muerte", humano.fechaMuerte?.texto() ?: "Desconocida")
            FilaDato("Destino acumulado", "${humano.destinoNeto.roundToInt()}")
        }
    }
}

@Composable
private fun FotoConNombre(
    fotoUrl: String,
    titulo: String,
    nombre: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (fotoUrl.isNotBlank()) {
            AsyncImage(
                model = fotoUrl,
                contentDescription = "Foto de $nombre",
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            //Sin foto: un hueco del mismo tamaño
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text("Sin foto")
            }
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = nombre,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun FilaDato(nombre: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(nombre)
        Text(valor)
    }
}