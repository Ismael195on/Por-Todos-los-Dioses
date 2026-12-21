package com.example.todoslosdioses.logic

object TextoLogica {
    private val tildes = mapOf(
        'á' to 'a',
        'é' to 'e',
        'í' to 'i',
        'ó' to 'o',
        'ú' to 'u',
        'ü' to 'u'
    )

    fun normalizar(texto: String): String {

        val sinTildes = texto.lowercase()
            .map { letra -> tildes[letra] ?: letra }
            .joinToString("")

        //pasa lo diferente de letra o numero a ser un espacio
        val sinSignos = sinTildes
            .map { letra -> if (letra.isLetterOrDigit()) letra else ' ' }
            .joinToString("")

        return sinSignos
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
}