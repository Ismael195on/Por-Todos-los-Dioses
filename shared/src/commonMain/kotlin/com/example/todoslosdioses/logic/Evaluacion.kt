package com.example.todoslosdioses.logic

data class Evaluacion(
    val superada: Boolean,
    val coincidencias: Int,
    val totalPalabras: Int,
    val porcentajeObtenido: Double,
    val deltaDestino: Double
)