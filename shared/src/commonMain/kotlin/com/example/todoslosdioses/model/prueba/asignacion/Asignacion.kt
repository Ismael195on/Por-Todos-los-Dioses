package com.example.todoslosdioses.model.prueba.asignacion

import dev.gitlive.firebase.firestore.Timestamp
data class Asignacion(
    val humanoId: String = "",
    val modoAsignacion: ModoAsignacion = ModoAsignacion.PUNTUAL,
    val estado: EstadoAsignacion = EstadoAsignacion.PENDIENTE,
    val fechaAsignacion: Timestamp? = null
)
