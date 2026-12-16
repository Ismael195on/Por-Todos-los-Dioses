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

fun com.example.todoslosdioses.model.prueba.resultado.ResultadoDocument.toDomain(): com.example.todoslosdioses.model.prueba.resultado.Resultado =
    _root_ide_package_.com.example.todoslosdioses.model.prueba.resultado.Resultado(
        humanoId = humanoId,
        superada = superada,
        deltaDestino = deltaDestino,
        respuestaTexto = respuestaTexto,
        valoracionElegida = valoracionElegida,
        opcionElegida = opcionElegida,
        fechaResolucion = fechaResolucion
    )

fun com.example.todoslosdioses.model.prueba.resultado.Resultado.toDocument(): com.example.todoslosdioses.model.prueba.resultado.ResultadoDocument =
    _root_ide_package_.com.example.todoslosdioses.model.prueba.resultado.ResultadoDocument(
        humanoId = humanoId,
        superada = superada,
        deltaDestino = deltaDestino,
        respuestaTexto = respuestaTexto,
        valoracionElegida = valoracionElegida,
        opcionElegida = opcionElegida,
        fechaResolucion = fechaResolucion
    )