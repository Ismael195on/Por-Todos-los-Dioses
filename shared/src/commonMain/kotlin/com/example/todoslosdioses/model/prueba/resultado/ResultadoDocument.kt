package com.example.todoslosdioses.model.prueba.resultado

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class ResultadoDocument(
    @DocumentId val humanoId: String = "",
    val superada: Boolean = false,
    val deltaDestino: Double = 0.0,
    val respuestaTexto: String = "",
    val valoracionElegida: Double = 0.0,
    val opcionElegida: String = "",
    val fechaResolucion: Timestamp? = null
)

fun ResultadoDocument.toDomain(): Resultado =
    Resultado(
        humanoId = humanoId,
        superada = superada,
        deltaDestino = deltaDestino,
        respuestaTexto = respuestaTexto,
        valoracionElegida = valoracionElegida,
        opcionElegida = opcionElegida,
        fechaResolucion = fechaResolucion
    )

fun Resultado.toDocument(): ResultadoDocument =
    ResultadoDocument(
        humanoId = humanoId,
        superada = superada,
        deltaDestino = deltaDestino,
        respuestaTexto = respuestaTexto,
        valoracionElegida = valoracionElegida,
        opcionElegida = opcionElegida,
        fechaResolucion = fechaResolucion
    )
