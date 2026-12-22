package com.example.todoslosdioses.model.prueba

import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.Atributo
import kotlinx.serialization.Serializable


@Serializable
data class PruebaDocument(
    val id: String = "",
    val diosId: String = "",
    val tipo: String = PruebaTipo.PUNTUAL.firestoreValue,
    val atributo: String? = null,
    val dificultadPorcentaje: Double? = null,
    val palabrasClave: List<String>? = null,
    val porcentajePalabrasMinimo: Double? = null,
    val valoracionObjetivo: Double? = null,
    val opcionCorrecta: String? = null,
    val opcionErronea: String? = null,
    val descripcionOrPregunta: String = "",
    val destinoAcierto: Double = 0.0,
    val destinoFallo: Double = 0.0
)

// Mappers 

fun PruebaDocument.toDomain(): PruebaBase = when (PruebaTipo.fromFirestore(tipo)) {
    PruebaTipo.ORACULO_LIBRE -> OraculoLibre(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        palabrasClave = palabrasClave.orEmpty(),
        porcentajePalabrasMinimo = porcentajePalabrasMinimo ?: 0.0
    )
    PruebaTipo.ORACULO_VALORACION -> OraculoValoracion(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = Atributo.fromFirestore(atributo),
        valoracionObjetivo = valoracionObjetivo ?: 0.0
    )
    PruebaTipo.ORACULO_ELECCION -> OraculoEleccion(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = Atributo.fromFirestore(atributo),
        opcionCorrecta = opcionCorrecta.orEmpty(),
        opcionErronea = opcionErronea.orEmpty()
    )
    PruebaTipo.PUNTUAL -> PruebaPuntual(
        id = id,
        diosId = diosId,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo,
        atributo = Atributo.fromFirestore(atributo),
        dificultadPorcentaje = dificultadPorcentaje ?: 0.0
    )
}

fun PruebaBase.toDocument(): PruebaDocument = when (this) {
    is OraculoLibre -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.ORACULO_LIBRE.firestoreValue,
        palabrasClave = palabrasClave,
        porcentajePalabrasMinimo = porcentajePalabrasMinimo,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is OraculoValoracion -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.ORACULO_VALORACION.firestoreValue,
        atributo = atributo.firestoreValue,
        valoracionObjetivo = valoracionObjetivo,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is OraculoEleccion -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.ORACULO_ELECCION.firestoreValue,
        atributo = atributo.firestoreValue,
        opcionCorrecta = opcionCorrecta,
        opcionErronea = opcionErronea,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    is PruebaPuntual -> PruebaDocument(
        id = id,
        diosId = diosId,
        tipo = PruebaTipo.PUNTUAL.firestoreValue,
        atributo = atributo.firestoreValue,
        dificultadPorcentaje = dificultadPorcentaje,
        descripcionOrPregunta = descripcionOrPregunta,
        destinoAcierto = destinoAcierto,
        destinoFallo = destinoFallo
    )
    else -> throw IllegalArgumentException("Tipo de prueba no soportado}")
}
