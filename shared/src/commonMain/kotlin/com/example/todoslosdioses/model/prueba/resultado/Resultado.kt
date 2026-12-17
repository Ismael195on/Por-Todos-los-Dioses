package com.example.todoslosdioses.model.prueba.resultado

import dev.gitlive.firebase.firestore.Timestamp
data class Resultado(
    val humanoId: String = "",
    val superada: Boolean = false,
    val deltaDestino: Double = 0.0,
    val respuestaTexto: String = "",
    val valoracionElegida: Double = 0.0,
    val opcionElegida: String = "",
    val fechaResolucion: Timestamp? = null
)