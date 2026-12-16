package com.example.todoslosdioses.model.prueba

import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.Atributo
import com.google.firebase.firestore.DocumentId
import kotlin.collections.orEmpty
import kotlin.text.orEmpty

// Documento
data class PruebaDocument(
    @DocumentId val id: String = "",
    val diosId: String = "",
    val tipo: String = PruebaTipo.PUNTUAL.firestoreValue,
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

fun com.example.todoslosdioses.model.prueba.PruebaDocument.toDomain(): com.example.todoslosdioses.model.prueba.PruebaBase = when (PruebaTipo.Companion.fromFirestore(tipo)) {
    PruebaTipo.ORACULO_LIBRE -> tipo.OraculoLibre(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        palabrasClave = palabrasClave.orEmpty(),
        porcentajePalabrasMinimo = porcentajePalabrasMinimo ?: 0.0
    )
    PruebaTipo.ORACULO_VALORACION -> tipo.OraculoValoracion(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = Atributo.fromFirestore(atributo),
        valoracionObjetivo = valoracionObjetivo ?: 0.0
    )
    PruebaTipo.ORACULO_ELECCION -> tipo.OraculoEleccion(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = Atributo.fromFirestore(atributo),
        opcionCorrecta = opcionCorrecta.orEmpty()
    )
    PruebaTipo.PUNTUAL -> tipo.PruebaPuntual(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = Atributo.fromFirestore(atributo),
        dificultadPorcentaje = dificultadPorcentaje ?: 0.0
    )
}

fun com.example.todoslosdioses.model.prueba.PruebaBase.toDocument(): com.example.todoslosdioses.model.prueba.PruebaDocument = when (this) {
    is com.example.todoslosdioses.model.prueba.tipo.OraculoLibre -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.ORACULO_LIBRE.firestoreValue,
        palabrasClave = palabrasClave,
        porcentajePalabrasMinimo = porcentajePalabrasMinimo,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.ORACULO_VALORACION.firestoreValue,
        atributo = atributo.firestoreValue,
        valoracionObjetivo = valoracionObjetivo,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.ORACULO_ELECCION.firestoreValue,
        atributo = atributo.firestoreValue,
        opcionCorrecta = opcionCorrecta,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.PUNTUAL.firestoreValue,
        atributo = atributo.firestoreValue,
        dificultadPorcentaje = dificultadPorcentaje,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    else -> PruebaDocument(
        id = PruebaBase.id,
        diosId = PruebaBase.diosId,
        tipo = PruebaBase.tipo.firestoreValue,
        descripcionOrPregunta = PruebaBase.descripcionOrPregunta,
        destinoAcierto = PruebaBase.destinoAcierto,
        destinoFallo = PruebaBase.destinoFallo
    )
}
