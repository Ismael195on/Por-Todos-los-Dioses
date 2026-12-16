package com.example.todoslosdioses.model.appdata.prueba

import com.example.todoslosdioses.model.appdata.PruebaConAtributo

data class PruebaPuntual(
    override val id: String = "",
    override val diosId: String = "",
    override val descripcionOrPregunta: String = "",
    override val destinoAcierto: Double = 0.0,
    override val destinoFallo: Double = 0.0,
    override val atributo: String = "",
    val dificultadPorcentaje: Double = 0.0
) : PruebaConAtributo()