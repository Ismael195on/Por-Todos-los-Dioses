package com.example.todoslosdioses.model.configuracionparametros

import com.google.firebase.firestore.DocumentId

data class ConfiguracionDocument(
    @DocumentId val id: String = "parametros",
    val destinoMinimoEliseos: Double = 0.0,
    val porcentajePalabrasDefecto: Double = 0.0,
    val actualizadoPorDiosId: String = ""
)

fun ConfiguracionDocument.toDomain(): ConfiguracionParametros =
    ConfiguracionParametros(
        id = id,
        destinoMinimoEliseos = destinoMinimoEliseos,
        porcentajePalabrasDefecto = porcentajePalabrasDefecto,
        actualizadoPorDiosId = actualizadoPorDiosId
    )

fun ConfiguracionParametros.toDocument(): ConfiguracionDocument =
    ConfiguracionDocument(
        id = id,
        destinoMinimoEliseos = destinoMinimoEliseos,
        porcentajePalabrasDefecto = porcentajePalabrasDefecto,
        actualizadoPorDiosId = actualizadoPorDiosId
    )
