package com.example.todoslosdioses.model.prueba.asignacion

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class AsignacionDocument(
    @DocumentId val humanoId: String = "",
    val modoAsignacion: String = _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.ModoAsignacion.PUNTUAL.firestoreValue,
    val estado: String = _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion.PENDIENTE.firestoreValue,
    val fechaAsignacion: Timestamp? = null
)

fun com.example.todoslosdioses.model.prueba.asignacion.AsignacionDocument.toDomain(): com.example.todoslosdioses.model.prueba.asignacion.Asignacion =
    _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.Asignacion(
        humanoId = humanoId,
        modoAsignacion = _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.ModoAsignacion.Companion.fromFirestore(
            modoAsignacion
        ),
        estado = _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion.Companion.fromFirestore(
            estado
        ),
        fechaAsignacion = fechaAsignacion
    )

fun com.example.todoslosdioses.model.prueba.asignacion.Asignacion.toDocument(): com.example.todoslosdioses.model.prueba.asignacion.AsignacionDocument =
    _root_ide_package_.com.example.todoslosdioses.model.prueba.asignacion.AsignacionDocument(
        humanoId = humanoId,
        modoAsignacion = modoAsignacion.firestoreValue,
        estado = estado.firestoreValue,
        fechaAsignacion = fechaAsignacion
    )
