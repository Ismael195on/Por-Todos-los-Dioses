package com.example.todoslosdioses.ui.util

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.prueba.PruebaTipo

//Basicamente para hacer mi tarea de "Normalizacion de texto", aqui estan los textos para el que el Usuario los vea bonitos

//Nombre que se enseña en pantalla para cada atributo
fun Atributo.texto(): String = when (this) {
    Atributo.SABIDURIA -> "Sabiduría"
    Atributo.NOBLEZA -> "Nobleza"
    Atributo.VIRTUD -> "Virtud"
    Atributo.MALDAD -> "Maldad"
    Atributo.AUDACIA -> "Audacia"
}

//Nombre que se enseña en pantalla para cada tipo de prueba
fun PruebaTipo.texto(): String = when (this) {
    PruebaTipo.PUNTUAL -> "Prueba puntual"
    PruebaTipo.ORACULO_LIBRE -> "Oráculo · respuesta libre"
    PruebaTipo.ORACULO_VALORACION -> "Oráculo · valoración"
    PruebaTipo.ORACULO_ELECCION -> "Oráculo · elección"
}