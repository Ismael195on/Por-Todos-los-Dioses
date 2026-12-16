package com.example.todoslosdioses.model.appdata.prueba.asignacion

data class Asignacion(
    val humanoId: String = "",
    val modoAsignacion: String = "puntual",
    val estado: String = "pendiente",
    val fechaAsignacion: Timestamp? = null
)