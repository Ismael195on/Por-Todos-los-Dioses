package com.example.todoslosdioses.model.appdata.prueba

import com.example.todoslosdioses.model.appdata.PruebaBase

data class OraculoLibre(
    override val id: String = "",
    override val diosId: String = "",
    override val descripcionOrPregunta: String = "",
    override val destinoAcierto: Double = 0.0,
    override val destinoFallo: Double = 0.0,
    val palabrasClave: List<String> = emptyList(),
    val porcentajePalabrasMinimo: Double = 0.0
) : PruebaBase()