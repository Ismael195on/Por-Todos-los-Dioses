package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import java.text.Normalizer


object OraculoEleccionLogica {

    //Las dos opciones desordenadas, para que la correcta no salga siempre primera
    //Quito las vacias por si es una prueba antigua sin opcionErronea

    fun opcionesDesordenadas(prueba: OraculoEleccion): List<String> {
        return listOf(prueba.opcionCorrecta, prueba.opcionErronea)
            .filter { it.isNotBlank() }
            .shuffled()
    }

    //Se supera si elige la correcta
    fun resolver(prueba: OraculoEleccion, opcionElegida: String): Boolean {
        return opcionElegida == prueba.opcionCorrecta
    }

    fun evaluarOraculoLibre(prueba: OraculoLibre, respuesta: String): Evaluacion {
        val respuestaNormalizada = respuesta.normalizarTexto()
        val tokensRespuesta = respuestaNormalizada
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .toSet()

        val palabrasNormalizadas = prueba.palabrasClave
            .map { it.normalizarTexto().trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val total = palabrasNormalizadas.size
        if (total == 0) {
            // Sin palabras clave configuradas: se considera superada si hay respuesta no vacía
            val superada = respuestaNormalizada.isNotBlank()
            return Evaluacion(
                superada = superada,
                coincidencias = 0,
                totalPalabras = 0,
                porcentajeObtenido = if (superada) 100.0 else 0.0,
                deltaDestino = if (superada) prueba.destinoAcierto else prueba.destinoFallo
            )
        }

        val coincidencias = palabrasNormalizadas.count { clave ->
            if (clave.contains(" ")) {
                respuestaNormalizada.contains(clave)
            } else {
                tokensRespuesta.contains(clave) || respuestaNormalizada.contains(clave)
            }
        }

        val porcentaje = (coincidencias.toDouble() / total.toDouble()) * 100.0
        val superada = porcentaje >= prueba.porcentajePalabrasMinimo

        return Evaluacion(
            superada = superada,
            coincidencias = coincidencias,
            totalPalabras = total,
            porcentajeObtenido = porcentaje,
            deltaDestino = if (superada) prueba.destinoAcierto else prueba.destinoFallo
        )
    }

    private fun String.normalizarTexto(): String {
        val sinTildes = Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return sinTildes
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}