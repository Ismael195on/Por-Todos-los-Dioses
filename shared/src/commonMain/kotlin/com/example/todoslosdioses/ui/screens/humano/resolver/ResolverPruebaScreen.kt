package com.example.todoslosdioses.ui.screens.humano.resolver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.logic.PruebaPuntualLogica
import com.example.todoslosdioses.model.prueba.resultado.Resultado
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import com.example.todoslosdioses.ui.screens.humano.pruebas.PruebaInfo
import com.example.todoslosdioses.ui.util.texto
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.todoslosdioses.logic.OraculoEleccionLogica
import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion

@Composable
fun ResolverPruebaScreen(
    onVolver: () -> Unit,
    resolverViewModel: ResolverPruebaViewModel = viewModel { ResolverPruebaViewModel() }
) {
    val prueba by resolverViewModel.prueba.collectAsState()
    val error by resolverViewModel.error.collectAsState()
    val guardando by resolverViewModel.guardando.collectAsState()
    val resultado by resolverViewModel.resultado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Resolver prueba",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp)
        )

        val pruebaActual = prueba

        when {
            pruebaActual == null -> {
                Text(
                    text = "No se ha seleccionado ninguna prueba",
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = onVolver) {
                    Text("Volver")
                }
            }
            else -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    PruebaInfo(
                        prueba = pruebaActual,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                when (pruebaActual) {
                    is PruebaPuntual -> ContenidoPuntual(
                        prueba = pruebaActual,
                        activo = resultado == null && !guardando,
                        onIntentar = { resolverViewModel.resolverPuntual() }
                    )
                    is OraculoEleccion -> ContenidoEleccion(
                        prueba = pruebaActual,
                        activo = resultado == null && !guardando,
                        onElegir = { opcion -> resolverViewModel.resolverEleccion(opcion) }
                    )
                    is OraculoLibre -> ContenidoLibre(
                        prueba = pruebaActual,
                        activo = resultado == null && !guardando,
                        onResponder = { texto -> resolverViewModel.resolverLibre(texto) }
                    )
                    is OraculoValoracion -> ContenidoValoracion(
                        prueba = pruebaActual,
                        activo = resultado == null && !guardando,
                        onValorar = { valor -> resolverViewModel.resolverValoracion(valor) }
                    )

                    else -> Text("Este tipo de prueba todavía no se puede resolver")
                }

                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                error?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                resultado?.let {
                    ResultadoCard(it)
                    Button(
                        onClick = onVolver,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Volver a mis pruebas")
                    }
                }
            }
        }
    }
}

@Composable
private fun ContenidoPuntual(
    prueba: PruebaPuntual,
    activo: Boolean,
    onIntentar: () -> Unit
) {
    val humano = Sesion.usuarioActual as? Humano
    val valor = humano?.caracteristicas?.getValorAtributo(prueba.atributo) ?: 0

    val probabilidad = PruebaPuntualLogica.calcularProbabilidad(valor, prueba.dificultadPorcentaje)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        //Esto no tenia ni idea de como rondearlo..
        Text("Dificultad: ${prueba.dificultadPorcentaje.roundToInt()} %")
        Text("Tu ${prueba.atributo.texto().lowercase()}: $valor de 5")
        Text("Probabilidad de superarla: ${(probabilidad * 100).roundToInt()} %")
        Button(
            onClick = onIntentar,
            enabled = activo,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Intentar la prueba")
        }
    }
}

@Composable
private fun ContenidoEleccion(
    prueba: OraculoEleccion,
    activo: Boolean,
    onElegir: (String) -> Unit
) {
    //remember con la prueba como clave: se desordenan una sola vez
    //y no cambian de sitio cada vez que la pantalla se recompone
    val opciones = remember(prueba.id) { OraculoEleccionLogica.opcionesDesordenadas(prueba) }
    var elegida by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (opciones.size < 2) {
            Text(
                text = "Esta prueba no tiene bien configuradas sus opciones",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text("Elige una opción", style = MaterialTheme.typography.bodySmall)

            opciones.forEach { opcion ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = elegida == opcion,
                        onClick = { elegida = opcion },
                        enabled = activo
                    )
                    Text(opcion)
                }
            }

            Button(
                onClick = { elegida?.let { onElegir(it) } },
                enabled = activo && elegida != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Elegir")
            }
        }
    }
}

@Composable
private fun ContenidoLibre(
    prueba: OraculoLibre,
    activo: Boolean,
    onResponder: (String) -> Unit
) {
    // Lo que escribe es solo estado de la UI, por eso va en remember y no en el ViewModel
    var respuesta by remember(prueba.id) { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Los dioses buscan ciertas palabras en tu respuesta",
            style = MaterialTheme.typography.bodySmall
        )
        if (prueba.palabrasClave.isNotEmpty()) {
            Text(
                text = "Coincidencia mínima requerida: ${prueba.porcentajePalabrasMinimo.roundToInt()} %",
                style = MaterialTheme.typography.bodySmall
            )
        }
        OutlinedTextField(
            value = respuesta,
            onValueChange = { respuesta = it },
            label = { Text("Tu respuesta") },
            enabled = activo,
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onResponder(respuesta.trim()) },
            enabled = activo && respuesta.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Responder")
        }
    }
}


@Composable
private fun ContenidoValoracion(
    prueba: OraculoValoracion,
    activo: Boolean,
    onValorar: (Int) -> Unit
) {
    val humano = Sesion.usuarioActual as? Humano
    val valorAtributo = humano?.caracteristicas?.getValorAtributo(prueba.atributo) ?: 0
    var valoracion by remember(prueba.id) { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Elige una valoración del 1 al 5",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "Tu ${prueba.atributo.texto().lowercase()}: $valorAtributo de 5",
            style = MaterialTheme.typography.bodySmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (1..5).forEach { nota ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RadioButton(
                        selected = valoracion == nota,
                        onClick = { valoracion = nota },
                        enabled = activo
                    )
                    Text(nota.toString())
                }
            }
        }

        Button(
            onClick = { valoracion?.let { onValorar(it) } },
            enabled = activo && valoracion != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar valoración")
        }
    }
}


@Composable
private fun ContenidoValoracion(
    activo: Boolean,
    onValorar: (Int) -> Unit
) {
    var elegida by remember { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Valora del 1 (nada) al 5 (mucho)", style = MaterialTheme.typography.bodySmall)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            (1..5).forEach { valor ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RadioButton(
                        selected = elegida == valor,
                        onClick = { elegida = valor },
                        enabled = activo
                    )
                    Text("$valor")
                }
            }
        }

        Button(
            onClick = { elegida?.let { onValorar(it) } },
            enabled = activo && elegida != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Responder")
        }
    }
}

@Composable
private fun ResultadoCard(resultado: Resultado) {
    val colores = if (resultado.superada) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    }
    val signo = if (resultado.deltaDestino >= 0) "+" else ""
    val humano = Sesion.usuarioActual as? Humano

    Card(colors = colores, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (resultado.superada) "¡Prueba superada!" else "Prueba fallada",
                style = MaterialTheme.typography.titleLarge
            )
            Text("Destino: $signo${resultado.deltaDestino}")
            if (humano != null) {
                Text("Tu destino ahora es ${humano.destinoNeto}")
            }
        }
    }
}