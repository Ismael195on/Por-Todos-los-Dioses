package com.example.todoslosdioses.model.configuracionparametros

import com.google.firebase.firestore.DocumentId

data class ConfiguracionDocument(
    @DocumentId val id: String = "parametros",
    val destinoMinimoEliseos: Double = 0.0,
    val porcentajePalabrasDefecto: Double = 0.0,
    val actualizadoPorDiosId: String = ""
)

fun com.example.todoslosdioses.model.configuracionparametros.ConfiguracionDocument.toDomain(): com.example.todoslosdioses.model.configuracionparametros.ConfiguracionParametros =
    _root_ide_package_.com.example.todoslosdioses.model.configuracionparametros.ConfiguracionParametros(
        id = id,
        destinoMinimoEliseos = destinoMinimoEliseos,
        porcentajePalabrasDefecto = porcentajePalabrasDefecto,
        actualizadoPorDiosId = actualizadoPorDiosId
    )

fun com.example.todoslosdioses.model.configuracionparametros.ConfiguracionParametros.toDocument(): com.example.todoslosdioses.model.configuracionparametros.ConfiguracionDocument =
    _root_ide_package_.com.example.todoslosdioses.model.configuracionparametros.ConfiguracionDocument(
        id = id,
        destinoMinimoEliseos = destinoMinimoEliseos,
        porcentajePalabrasDefecto = porcentajePalabrasDefecto,
        actualizadoPorDiosId = actualizadoPorDiosId
    )