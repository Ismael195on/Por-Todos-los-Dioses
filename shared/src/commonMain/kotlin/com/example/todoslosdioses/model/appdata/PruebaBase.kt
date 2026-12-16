package com.example.todoslosdioses.model.appdata

abstract class PruebaBase {
    abstract val id: String
    abstract val diosId: String
    abstract val descripcionOrPregunta: String
    abstract val destinoAcierto: Double
    abstract val destinoFallo: Double
}