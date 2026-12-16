package com.example.todoslosdioses.model.prueba.tipo

import com.example.todoslosdioses.model.prueba.PruebaConAtributo
import com.example.todoslosdioses.model.prueba.PruebaTipo
import com.example.todoslosdioses.model.Atributo

data class OraculoEleccion(
    override val id: String = "",
    override val diosId: String = "",
    override val descripcionOrPregunta: String = "",
    override val destinoAcierto: Double = 0.0,
    override val destinoFallo: Double = 0.0,
    override val atributo: Atributo = Atributo.SABIDURIA,
    val opcionCorrecta: String = ""
) : com.example.todoslosdioses.model.prueba.PruebaConAtributo() {
    override val tipo: PruebaTipo = PruebaTipo.ORACULO_ELECCION
}

