package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre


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

    fun resolver(prueba: OraculoLibre, respuesta: String): Boolean {
        val porcentaje = calcularPorcentaje(respuesta, prueba.palabrasClave)
        return porcentaje >= prueba.porcentajePalabrasMinimo
    }
}