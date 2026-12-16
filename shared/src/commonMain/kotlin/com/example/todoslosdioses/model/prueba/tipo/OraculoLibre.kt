package com.example.todoslosdioses.model.prueba.tipo

import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.PruebaTipo

data class OraculoLibre(
    override val id: String = "",
    override val diosId: String = "",
    override val descripcionOrPregunta: String = "",
    override val destinoAcierto: Double = 0.0,
    override val destinoFallo: Double = 0.0,
    val palabrasClave: List<String> = emptyList(),
    val porcentajePalabrasMinimo: Double = 0.0
) : com.example.todoslosdioses.model.prueba.PruebaBase() {
    override val tipo: com.example.todoslosdioses.model.prueba.PruebaTipo = _root_ide_package_.com.example.todoslosdioses.model.prueba.PruebaTipo.ORACULO_LIBRE
}