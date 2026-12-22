package com.example.todoslosdioses.ui.screens.purebas.create

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.PruebaTipo
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion

data class CrearPruebasFormState(
    val tipoSeleccionado: PruebaTipo? = null,
    val pasoActualIndex: Int = 0,
    val descripcion: String = "",
    val enunciadoPregunta: String = "",
    val palabrasClaveTexto: String = "",
    val atributoSeleccionado: Atributo? = null,
    val dificultadPorcentaje: Float = 50f,
    val destinoPuntos: String = "15",
    val opcionCorrecta: String = "",
    val opcionErronea: String = "",
    val porcentajePalabrasMinimo: Double = 0.0,
    val valoracionObjetivo: Double = 0.0,
) {
    /** Secuencia dinámica de pasos según la elección del paso 1 */
    val pasos: List<PasoFormulario>
        get() = when (tipoSeleccionado) {
            null -> listOf(PasoFormulario.SELECCION_TIPO)
            PruebaTipo.PUNTUAL -> listOf(
                PasoFormulario.SELECCION_TIPO,
                PasoFormulario.DESCRIPCION_PUNTUAL,
                PasoFormulario.ATRIBUTO,
                PasoFormulario.DIFICULTAD,
                PasoFormulario.DESTINO,
                PasoFormulario.RESUMEN
            )
            PruebaTipo.ORACULO_LIBRE -> listOf(
                PasoFormulario.SELECCION_TIPO,
                PasoFormulario.ENUNCIADO_PREGUNTA,
                PasoFormulario.PALABRAS_CLAVE,
                PasoFormulario.PORCENTAJE_PALABRAS,
                PasoFormulario.DESTINO,
                PasoFormulario.RESUMEN
            )
            PruebaTipo.ORACULO_VALORACION -> listOf(
                PasoFormulario.SELECCION_TIPO,
                PasoFormulario.ENUNCIADO_PREGUNTA,
                PasoFormulario.ATRIBUTO,
                PasoFormulario.VALORACION_OBJETIVO,
                PasoFormulario.DESTINO,
                PasoFormulario.RESUMEN
            )
            PruebaTipo.ORACULO_ELECCION -> listOf(
                PasoFormulario.SELECCION_TIPO,
                PasoFormulario.ENUNCIADO_PREGUNTA,
                PasoFormulario.ATRIBUTO,
                PasoFormulario.OPCION_CORRECTA,
                PasoFormulario.OPCION_ERRONEA,
                PasoFormulario.DESTINO,
                PasoFormulario.RESUMEN
            )
        }

    val pasoActual: PasoFormulario
        get() = pasos.getOrElse(pasoActualIndex) { PasoFormulario.SELECCION_TIPO }

    val progreso: Float
        get() = if (pasos.size <= 1) 0f else (pasoActualIndex + 1f) / pasos.size.toFloat()

    val puedeAvanzar: Boolean
        get() = when (pasoActual) {
            PasoFormulario.SELECCION_TIPO -> tipoSeleccionado != null
            PasoFormulario.DESCRIPCION_PUNTUAL -> descripcion.isNotBlank()
            PasoFormulario.ENUNCIADO_PREGUNTA -> enunciadoPregunta.isNotBlank()
            PasoFormulario.PALABRAS_CLAVE -> palabrasClaveTexto.split(",").any { it.trim().isNotEmpty() }
            PasoFormulario.ATRIBUTO -> atributoSeleccionado != null
            PasoFormulario.DIFICULTAD -> dificultadPorcentaje in 1f..100f
            PasoFormulario.DESTINO -> destinoPuntos.toIntOrNull()?.let { it > 0 } == true
            PasoFormulario.OPCION_CORRECTA -> opcionCorrecta.isNotBlank()
            PasoFormulario.OPCION_ERRONEA -> opcionErronea.isNotBlank() && !opcionErronea.trim().equals(opcionCorrecta.trim(), ignoreCase = true)
            PasoFormulario.VALORACION_OBJETIVO -> valoracionObjetivo in 1f..100f
            PasoFormulario.PORCENTAJE_PALABRAS -> porcentajePalabrasMinimo in 1.0..100.0
            PasoFormulario.RESUMEN -> true
        }

    fun toPruebaBase (
        diosId: String,
        palabrasClave: List<String>
    ): PruebaBase {



        return when (tipoSeleccionado) {
            PruebaTipo.PUNTUAL -> {
                    if (atributoSeleccionado == null) error("Atributo no puede ser nulo")
                    val destino = destinoPuntos.toDoubleOrNull() ?: 0.0
                    PruebaPuntual(
                        diosId = diosId,
                        descripcionOrPregunta = descripcion.trim(),
                        destinoAcierto = destino,
                        destinoFallo = -destino,
                        atributo = atributoSeleccionado,
                        dificultadPorcentaje = dificultadPorcentaje.toDouble()
                    )
            }

            PruebaTipo.ORACULO_ELECCION -> {
                if (atributoSeleccionado == null) error("Atributo no puede ser nulo")
                val destino = destinoPuntos.toDoubleOrNull() ?: 0.0

                OraculoEleccion(
                    diosId = diosId,
                    descripcionOrPregunta = enunciadoPregunta.trim(),
                    destinoAcierto = destino,
                    destinoFallo = -destino,
                    atributo = atributoSeleccionado,
                    opcionCorrecta = opcionCorrecta.trim(),
                    opcionErronea = opcionErronea.trim()
                )
            }

            PruebaTipo.ORACULO_LIBRE -> {
                val destino = destinoPuntos.toDoubleOrNull() ?: 0.0

                OraculoLibre(
                    diosId = diosId,
                    descripcionOrPregunta = enunciadoPregunta.trim(),
                    destinoAcierto = destino,
                    destinoFallo = -destino,
                    palabrasClave = palabrasClave,
                    porcentajePalabrasMinimo = porcentajePalabrasMinimo
                )
            }

            PruebaTipo.ORACULO_VALORACION -> {
                if (atributoSeleccionado == null) error("Atributo no puede ser nulo")
                val destino = destinoPuntos.toDoubleOrNull() ?: 0.0

                OraculoValoracion(
                    diosId = diosId,
                    descripcionOrPregunta = enunciadoPregunta.trim(),
                    destinoAcierto = destino,
                    destinoFallo = -destino,
                    atributo = atributoSeleccionado,
                    valoracionObjetivo = valoracionObjetivo
                )
            }

            else -> error("Tipo de prueba no soportado: $tipoSeleccionado")
        }
    }
}