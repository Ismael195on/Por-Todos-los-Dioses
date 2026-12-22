package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import java.text.Normalizer

object OraculoLibreLogica {

    //Normaliza las palabras clave y las separa
    fun palabrasClaveSueltas(palabrasClave: List<String>): List<String> {
        return palabrasClave
            .flatMap { clave -> TextoLogica.normalizar(clave).split(" ") }
            .filter { it.isNotBlank() }
            .distinct()
    }

    fun calcularPorcentaje(respuesta: String, palabrasClave: List<String>): Double {
        val claves = palabrasClaveSueltas(palabrasClave)
        if (claves.isEmpty()) return 0.0

        val palabrasRespuesta = TextoLogica.normalizar(respuesta).split(" ")
        val acertadas = claves.count { clave -> clave in palabrasRespuesta }

        return acertadas * 100.0 / claves.size
    }

    fun evaluar(prueba: OraculoLibre, respuesta: String): Evaluacion {
        val respuestaNorm = respuesta.normalizar()
        val tokens = respuestaNorm.split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()

        val palabrasNorm = prueba.palabrasClave
            .map { it.normalizar().trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val total = palabrasNorm.size
        if (total == 0) {
            val superada = respuestaNorm.isNotBlank()
            return Evaluacion(
                superada = superada,
                coincidencias = 0,
                totalPalabras = 0,
                porcentajeObtenido = if (superada) 100.0 else 0.0,
                deltaDestino = if (superada) prueba.destinoAcierto else prueba.destinoFallo
            )
        }

        val coincidencias = palabrasNorm.count { clave ->
            if (clave.contains(" ")) {
                respuestaNorm.contains(clave)
            } else {
                tokens.contains(clave) || respuestaNorm.contains(clave)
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

    fun resolver(prueba: OraculoLibre, respuesta: String): Boolean {
        val porcentaje = calcularPorcentaje(respuesta, prueba.palabrasClave)
        return porcentaje >= prueba.porcentajePalabrasMinimo
    }

    private fun String.normalizar(): String {
        val sinTildes = Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return sinTildes
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}