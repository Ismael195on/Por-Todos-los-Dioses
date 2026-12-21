package com.example.todoslosdioses.ui.screens.purebas.create

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.prueba.PruebaTipo

@Composable
fun CreatePruebasScreen(
    onVolverClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreatePruebasViewModel = viewModel { CreatePruebasViewModel() }
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Crear nueva prueba",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.progreso },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.tipoSeleccionado == null) "Paso 1"
                    else "Paso ${state.pasoActualIndex + 1} de ${state.pasos.size}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        if (state.pasoActualIndex == 0) onVolverClick()
                        else viewModel.onAtras()
                    }
                ) {
                    Text(if (state.pasoActualIndex == 0) "Cancelar" else "Atrás")
                }

                Button(
                    enabled = state.puedeAvanzar,
                    onClick = {
                        if (state.pasoActual == PasoFormulario.RESUMEN) {
                            viewModel.guardarPrueba()
                        } else {
                            viewModel.onSiguiente()
                        }
                    }
                ) {
                    Text(
                        if (state.pasoActual == PasoFormulario.RESUMEN) "Crear prueba"
                        else "Siguiente"
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = state.pasoActual,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            label = "paso_formulario"
        ) { paso ->
            when (paso) {
                PasoFormulario.SELECCION_TIPO -> PasoSeleccionTipo(
                    seleccionado = state.tipoSeleccionado,
                    onSelect = viewModel::onTipoSeleccionado
                )

                PasoFormulario.DESCRIPCION_PUNTUAL -> PasoTexto(
                    titulo = "Descripción de la prueba",
                    ayuda = "Ejemplo: Matar a la hidra de Lerna",
                    valor = state.descripcion,
                    onValorChange = viewModel::onDescripcionChange
                )

                PasoFormulario.ENUNCIADO_PREGUNTA -> PasoTexto(
                    titulo = "Enunciado de la pregunta",
                    ayuda = "Escribe la pregunta que planteará el Oráculo...",
                    valor = state.enunciadoPregunta,
                    onValorChange = viewModel::onEnunciadoPreguntaChange
                )

                PasoFormulario.PALABRAS_CLAVE -> PasoTexto(
                    titulo = "Palabras clave asociadas",
                    ayuda = "Sepáralas por comas (ej: felicidad, equilibrio, razón)",
                    valor = state.palabrasClaveTexto,
                    onValorChange = viewModel::onPalabrasClaveChange
                )

                PasoFormulario.ATRIBUTO -> PasoSeleccionAtributo(
                    seleccionado = state.atributoSeleccionado,
                    onSelect = viewModel::onAtributoSeleccionado
                )

                PasoFormulario.DIFICULTAD -> PasoDificultad(
                    dificultad = state.dificultadPorcentaje,
                    onChange = viewModel::onDificultadChange
                )

                PasoFormulario.DESTINO -> PasoDestino(
                    puntos = state.destinoPuntos,
                    onChange = { input ->
                        viewModel.onDestinoChange(input.filter { it.isDigit() })
                    }
                )

                PasoFormulario.OPCION_CORRECTA -> PasoOpcionCorrecta(
                    opcion = state.opcionCorrecta,
                    onChange = viewModel::onOpcionCorrectaChange
                )

                PasoFormulario.OPCION_ERRONEA -> PasoOpcionErronea(
                    opcion = state.opcionErronea,
                    opcionCorrecta = state.opcionCorrecta,
                    onChange = viewModel::onOpcionErroneaChange
                )

                PasoFormulario.PORCENTAJE_PALABRAS -> PasoPorcentajePalabras(
                    porcentaje = state.porcentajePalabrasMinimo,
                    onChange = viewModel::onPorcentajePalabrasChange
                )

                PasoFormulario.VALORACION_OBJETIVO -> PasoValoracionObjetivo(
                    valoracion = state.valoracionObjetivo,
                    onChange = viewModel::onValoracionObjetivoChange
                )

                PasoFormulario.RESUMEN -> PasoResumen(state = state)
            }
        }
    }
}


@Composable
private fun PasoSeleccionTipo(
    seleccionado: PruebaTipo?,
    onSelect: (PruebaTipo) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "¿Qué tipo de prueba quieres crear?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        PruebaTipo.entries.forEach { tipo ->
            val activo = tipo == seleccionado
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(tipo) },
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    width = if (activo) 2.dp else 1.dp,
                    color = if (activo) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                tonalElevation = if (activo) 4.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = activo, onClick = { onSelect(tipo) })
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(tipo.title, fontWeight = FontWeight.Bold)
                        Text(tipo.subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun PasoTexto(
    titulo: String,
    ayuda: String,
    valor: String,
    onValorChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            label = { Text(ayuda) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
    }
}

@Composable
private fun PasoSeleccionAtributo(
    seleccionado: Atributo?,
    onSelect: (Atributo) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Selecciona el atributo asociado",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Atributo.entries.forEach { atributo ->
            val activo = atributo == seleccionado
            FilterChip(
                selected = activo,
                onClick = { onSelect(atributo) },
                label = { Text(atributo.etiqueta) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PasoDificultad(
    dificultad: Float,
    onChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Porcentaje de dificultad",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "${dificultad.toInt()}%",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Slider(
            value = dificultad,
            onValueChange = onChange,
            valueRange = 1f..100f
        )
    }
}

@Composable
private fun PasoDestino(
    puntos: String,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Destino en juego",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = puntos,
            onValueChange = onChange,
            label = { Text("Cantidad de puntos (+/-)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PasoOpcionCorrecta(
    opcion: String,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Opción correcta del Oráculo",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "Indica el texto exacto o identificador de la respuesta válida.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = opcion,
            onValueChange = onChange,
            label = { Text("Ej: Opción A / El fuego") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
private fun PasoOpcionErronea(
    opcion: String,
    opcionCorrecta: String,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Opción errónea del Oráculo",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "El humano tendrá que elegir entre esta y la correcta (\"$opcionCorrecta\").",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = opcion,
            onValueChange = onChange,
            label = { Text("Ej: Opción B / El cuadro") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        //Aviso si ha puesto la misma que la correcta
        if (opcion.isNotBlank() && opcion.trim().equals(opcionCorrecta.trim(), ignoreCase = true)) {
            Text(
                "No puede ser igual que la opción correcta",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun PasoPorcentajePalabras(
    porcentaje: Double,
    onChange: (Double) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Porcentaje mínimo de palabras clave",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "${porcentaje.toInt()}%",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Slider(
            value = porcentaje.toFloat().coerceIn(0f, 100f),
            onValueChange = { onChange(it.toDouble()) },
            valueRange = 0f..100f
        )
    }
}

@Composable
private fun PasoValoracionObjetivo(
    valoracion: Double,
    onChange: (Double) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Valoración objetivo",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = valoracion.toString(),
            onValueChange = { input ->
                // Permite dígitos y un único separador decimal (. o ,)
                val filtrado = input.replace(',', '.').filter { it.isDigit() || it == '.' }
                if (filtrado.count { it == '.' } <= 1) onChange(filtrado.toDouble())
            },
            label = { Text("Valor numérico objetivo (ej: 7.5)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}


@Composable
private fun PasoResumen(state: CrearPruebasFormState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Resumen de la prueba",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider()
        Text("Tipo: ${state.tipoSeleccionado?.title}")
        when (state.tipoSeleccionado) {
            PruebaTipo.PUNTUAL -> {
                Text("Descripción: ${state.descripcion}")
                Text("Atributo: ${state.atributoSeleccionado?.etiqueta}")
                Text("Dificultad: ${state.dificultadPorcentaje.toInt()}%")
            }
            PruebaTipo.ORACULO_ELECCION -> {
                Text("Pregunta: ${state.enunciadoPregunta}")
                Text("Atributo: ${state.atributoSeleccionado?.etiqueta}")
                Text("Opción correcta: ${state.opcionCorrecta}")
                Text("Opción correcta: ${state.opcionCorrecta}")
                Text("Opción errónea: ${state.opcionErronea}")
            }
            PruebaTipo.ORACULO_LIBRE -> {
                Text("Pregunta: ${state.enunciadoPregunta}")
                Text("Palabras clave: ${state.palabrasClaveTexto}")
                Text("Mínimo palabras clave: ${state.porcentajePalabrasMinimo.toInt()}%")
            }
            PruebaTipo.ORACULO_VALORACION -> {
                Text("Pregunta: ${state.enunciadoPregunta}")
                Text("Atributo: ${state.atributoSeleccionado?.etiqueta}")
                Text("Valoración objetivo: ${state.valoracionObjetivo}")
            }

            null -> Unit
        }
        Text("Destino en juego: ±${state.destinoPuntos}")
    }
}