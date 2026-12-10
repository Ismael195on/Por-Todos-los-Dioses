package com.example.todoslosdioses.model.appdata

import androidx.compose.ui.platform.PlatformContext
import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.TipoPrueba
import kotlinx.serialization.Serializable

@Serializable
data class Prueba(
    //TODAS LAS PRUEBAS LO TIENEN (COMUN)
    val id : String = "",
    val diosId : String = "",
    val tipo : TipoPrueba = TipoPrueba.PUNTUAL,
    val descripcion : String = "",
    val atributo : Atributo = Atributo.SABIDURIA,
    val destino : Int = 0,

    //DEPENDE DE LAS PRUEBAS, LO USAN O NO
    //PUNTUAL
    val dificultad : Int? = null,
    //RESPUESTA LIBRE
    val palabrasClave : List<String> = emptyList(), //No hace falta ponerle null, ya que las listas pueden estar vacias
    //Eleccion
    val opciones : List<String> = emptyList(),
    val valorAtributo: Int? = null
)
