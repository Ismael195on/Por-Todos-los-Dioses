package com.example.todoslosdioses.model.prueba.asignacion

import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

@Serializable
data class AsignacionDocument(
    val humanoId: String = "",
    val modoAsignacion: String = ModoAsignacion.PUNTUAL.firestoreValue,
    val estado: String = EstadoAsignacion.PENDIENTE.firestoreValue,
    val fechaAsignacion: Timestamp? = null
)

fun AsignacionDocument.toDomain(): Asignacion =
    Asignacion(
        humanoId = humanoId,
        modoAsignacion = ModoAsignacion.fromFirestore(
            modoAsignacion
        ),
        estado = EstadoAsignacion.fromFirestore(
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
