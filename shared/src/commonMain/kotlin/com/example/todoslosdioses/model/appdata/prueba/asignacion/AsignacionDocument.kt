package com.example.todoslosdioses.model.appdata.prueba.asignacion

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class AsignacionDocument(
    @DocumentId val humanoId: String = "",
    val modoAsignacion: String = "puntual",
    val estado: String = "pendiente",
    val fechaAsignacion: Timestamp? = null
)

fun AsignacionDocument.toDomain(): Asignacion = Asignacion(
    humanoId = humanoId,
    modoAsignacion = modoAsignacion,
    estado = estado,
    fechaAsignacion = fechaAsignacion
)

fun Asignacion.toDocument(): AsignacionDocument = AsignacionDocument(
    humanoId = humanoId,
    modoAsignacion = modoAsignacion,
    estado = estado,
    fechaAsignacion = fechaAsignacion
)