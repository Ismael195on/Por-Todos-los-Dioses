package com.example.todoslosdioses.ui.screens.helpers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.user.UserBase

object Sesion {
    //Lo hago como un mutableStateOf, para que en las main.kt de cada App
    //se actualice cada vez que cambiamos el valor
    //pq si lo hago como una variable normal, no se actualiza y se queda como null
    var usuarioActual: UserBase? by mutableStateOf(null)

    //Cuando se inicia sesion o se registra el gmail queda guardado
    //para ahorrar llamadas a la base de datos
    //así al cambiar la contraseña no necesitamos llamar a otras funciones
    //y nos sirve con venir a Sesion
    var emailActual: String? by mutableStateOf(null)

    //Añado a la sesion la prueba seleccionada, para moverte desde las pruebas pendientes a la pantalla de hacer las pruebas
    var pruebaSeleccionada: PruebaBase? by mutableStateOf(null)
    var avisoPendientes = false
}

