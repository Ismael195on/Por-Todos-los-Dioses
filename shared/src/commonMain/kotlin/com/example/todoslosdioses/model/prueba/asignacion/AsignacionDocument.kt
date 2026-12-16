package com.example.todoslosdioses.model.prueba.asignacion

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class AsignacionDocument(
    @DocumentId val humanoId: String = "",
    val modoAsignacion: String = EstadoAsignacion.PUNTUAL.firestoreValue,
    val estado: String = EstadoAsignacion.PENDIENTE.firestoreValue,
    val fechaAsignacion: Timestamp? = null
)

fun AsignacionDocument.toDomain(): Asignacion =
    Asignacion(
        humanoId = humanoId,
        modoAsignacion = ModoAsignacion.Companion.fromFirestore(
            modoAsignacion
        ),
        estado = EstadoAsignacion.Companion.fromFirestore(
            estado
        ),
        fechaAsignacion = fechaAsignacion
    )

fun Asignacion.toDocument(): AsignacionDocument =
    AsignacionDocument(
        humanoId = humanoId,
        modoAsignacion = modoAsignacion.firestoreValue,
        estado = estado.firestoreValue,
        fechaAsignacion = fechaAsignacion
    )
