package com.example.todoslosdioses.model.prueba.tipo

import com.example.todoslosdioses.model.prueba.PruebaConAtributo
import com.example.todoslosdioses.model.prueba.PruebaTipo
import com.example.todoslosdioses.model.Atributo

data class PruebaPuntual(
    override val id: String = "",
    override val diosId: String = "",
    override val descripcionOrPregunta: String = "",
    override val destinoAcierto: Double = 0.0,
    override val destinoFallo: Double = 0.0,
    override val atributo: Atributo = Atributo.SABIDURIA,
    val dificultadPorcentaje: Double = 0.0
) : com.example.todoslosdioses.model.prueba.PruebaConAtributo() {
    override val tipo: com.example.todoslosdioses.model.prueba.PruebaTipo = _root_ide_package_.com.example.todoslosdioses.model.prueba.PruebaTipo.PUNTUAL
}