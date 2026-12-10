package com.example.todoslosdioses.model

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val id: String = "",
    val titulo: String = "",
    val anio: Int = 0,
    val director: String = "",
    val tipoPelicula: String = ""
)
