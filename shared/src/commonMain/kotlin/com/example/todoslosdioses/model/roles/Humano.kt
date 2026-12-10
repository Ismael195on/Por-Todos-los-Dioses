package com.example.todoslosdioses.model.roles

import com.example.todoslosdioses.model.DestinoFinal
import com.example.todoslosdioses.model.appdata.Caracteristicas
import kotlinx.serialization.Serializable

@Serializable
data class Humano(
    val uid : String = "", //Así unimos Usuario registrado con el humano nacido
    val nombre : String = "",
    val caracteristicas: Caracteristicas = Caracteristicas(),
    val diosId : String = "",
    val destino : Int = 0,
    val vivo : Boolean = true,
    val fechaMuerte : Long? = null,  //Estos dos pueden ser nulos, ya que hasta que mueren, deber ser nulos estos 2 ultimos campos, se inician con null
    val destinoFinal: DestinoFinal? = null //Va al tartaro o a los campos eliseos
)
