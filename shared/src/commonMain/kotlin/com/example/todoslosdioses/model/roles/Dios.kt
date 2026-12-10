package com.example.todoslosdioses.model.roles

import com.example.todoslosdioses.model.appdata.Caracteristicas
import kotlinx.serialization.Serializable

@Serializable
data class Dios(
    val id : String = "",
    val nombre : String = "",
    val uid : String = "",
    val caracteristicas: Caracteristicas = Caracteristicas()
)
