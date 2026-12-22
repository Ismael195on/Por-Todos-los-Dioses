package com.example.todoslosdioses.ui.util

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.prueba.PruebaTipo
import dev.gitlive.firebase.firestore.Timestamp
import java.text.SimpleDateFormat
import java.util.Date

//Basicamente para hacer mi tarea, aqui estan los textos para los enum class, para enseñar a usuarios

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

//Firestore guarda segundos y Date usa milisegundos, por eso el * 1000
fun Timestamp.texto(): String =
    SimpleDateFormat("dd/MM/yyyy").format(Date(seconds * 1000))