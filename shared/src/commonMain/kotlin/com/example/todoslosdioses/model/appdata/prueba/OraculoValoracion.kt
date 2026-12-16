package com.example.todoslosdioses.model.appdata.prueba

import com.example.todoslosdioses.model.appdata.PruebaConAtributo

data class OraculoValoracion(
    override val id: String = "",
    override val diosId: String = "",
    override val descripcionOrPregunta: String = "",
    override val destinoAcierto: Double = 0.0,
    override val destinoFallo: Double = 0.0,
    override val atributo: String = "",
    val valoracionObjetivo: Double = 0.0
) : PruebaConAtributo()