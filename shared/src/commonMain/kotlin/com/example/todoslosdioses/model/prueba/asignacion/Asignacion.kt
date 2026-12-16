package com.example.todoslosdioses.model.prueba.asignacion

import com.google.firebase.Timestamp

data class Asignacion(
    val humanoId: String = "",
    val modoAsignacion: com.example.todoslosdioses.model.prueba.asignacion.ModoAsignacion = _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.ModoAsignacion.PUNTUAL,
    val estado: com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion = _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion.PENDIENTE,
    val fechaAsignacion: Timestamp? = null
)