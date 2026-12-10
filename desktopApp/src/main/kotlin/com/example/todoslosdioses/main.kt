package com.example.todoslosdioses

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.todoslosdioses.data.initFirebase

fun main() {
    initFirebase()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "TodosLosDioses - Películas"
        ) {
            App()
        }
    }
}
