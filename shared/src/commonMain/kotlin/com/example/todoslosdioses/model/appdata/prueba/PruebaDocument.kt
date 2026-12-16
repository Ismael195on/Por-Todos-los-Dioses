package com.example.todoslosdioses.model.appdata.prueba

import com.example.todoslosdioses.model.appdata.PruebaBase
import com.google.firebase.firestore.DocumentId

// Documento
data class PruebaDocument(
    @DocumentId val id: String = "",
    val diosId: String = "",
    val tipo: String = "",
    val atributo: String? = null,
    val dificultadPorcentaje: Double? = null,
    val palabrasClave: List<String>? = null,
    val porcentajePalabrasMinimo: Double? = null,
    val valoracionObjetivo: Double? = null,
    val opcionCorrecta: String? = null,
    val descripcionOrPregunta: String = "",
    val destinoAcierto: Double = 0.0,
    val destinoFallo: Double = 0.0
)

// Mappers

fun PruebaDocument.toDomain(): PruebaBase = when (tipo) {
    "oraculo_libre" -> OraculoLibre(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        palabrasClave = palabrasClave.orEmpty(),
        porcentajePalabrasMinimo = porcentajePalabrasMinimo ?: 0.0
    )
    "oraculo_valoracion" -> OraculoValoracion(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = atributo.orEmpty(),
        valoracionObjetivo = valoracionObjetivo ?: 0.0
    )
    "oraculo_eleccion" -> OraculoEleccion(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = atributo.orEmpty(),
        opcionCorrecta = opcionCorrecta.orEmpty()
    )
    else -> PruebaPuntual(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = atributo.orEmpty(),
        dificultadPorcentaje = dificultadPorcentaje ?: 0.0
    )
}

fun PruebaBase.toDocument(): PruebaDocument = when (this) {
    is OraculoLibre -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = "oraculo_libre",
        palabrasClave = palabrasClave,
        porcentajePalabrasMinimo = porcentajePalabrasMinimo,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is OraculoValoracion -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = "oraculo_valoracion",
        atributo = atributo,
        valoracionObjetivo = valoracionObjetivo,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is OraculoEleccion -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = "oraculo_eleccion",
        atributo = atributo,
        opcionCorrecta = opcionCorrecta,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is PruebaPuntual -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = "puntual",
        atributo = atributo,
        dificultadPorcentaje = dificultadPorcentaje,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    else -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = "puntual",
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
}
