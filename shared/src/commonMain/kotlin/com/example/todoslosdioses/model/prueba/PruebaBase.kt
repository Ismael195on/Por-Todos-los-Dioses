package com.example.todoslosdioses.model.prueba

abstract class PruebaBase {
    abstract val id: String
    abstract val diosId: String
    abstract val tipo: PruebaTipo
    abstract val descripcionOrPregunta: String
    abstract val destinoAcierto: Double
    abstract val destinoFallo: Double
}