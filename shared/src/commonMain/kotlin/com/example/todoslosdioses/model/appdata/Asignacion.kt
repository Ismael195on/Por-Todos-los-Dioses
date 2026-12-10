package com.example.todoslosdioses.model.appdata

import kotlinx.serialization.Serializable

@Serializable
data class Asignacion(
    //Al asignar
    val id : String = "",
    val pruebaId : String = "",
    val humanoId : String = "",
    val diosId : String = "",
    val fechaAsignacion : Long = 0,
    val resuelta : Boolean = false,

    //Al ser respondida
    val respuesta : String? = null,
    val superada : Boolean? = null,
    val destinoAplicado : Int? = null,
    val fechaRespuesta : Long? = null
)
