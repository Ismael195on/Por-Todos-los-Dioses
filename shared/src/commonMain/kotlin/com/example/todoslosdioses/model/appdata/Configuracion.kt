package com.example.todoslosdioses.model.appdata

import kotlinx.serialization.Serializable

@Serializable
data class Configuracion(
    val umbralEliseo : Int = 50,
    val porcentajePalabrasClave : Int = 70   //Es el que pone en el enunciado como ejemplo
)
