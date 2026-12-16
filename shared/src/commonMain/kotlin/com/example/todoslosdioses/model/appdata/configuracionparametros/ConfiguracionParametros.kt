package com.example.todoslosdioses.model.appdata.configuracionparametros

data class ConfiguracionParametros(
    val id: String = "parametros",
    val destinoMinimoEliseos: Double = 0.0,
    val porcentajePalabrasDefecto: Double = 0.0,
    val actualizadoPorDiosId: String = ""
)