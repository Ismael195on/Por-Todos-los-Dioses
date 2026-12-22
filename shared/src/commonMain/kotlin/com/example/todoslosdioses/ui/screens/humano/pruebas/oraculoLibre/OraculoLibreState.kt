package com.example.todoslosdioses.ui.screens.humano.pruebas.oraculoLibre

import com.example.todoslosdioses.logic.Evaluacion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre

data class OraculoLibreState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val prueba: OraculoLibre? = null,
    val respuestaTexto: String = "",
    val errorMessage: String? = null,
    val evaluacion: Evaluacion? = null,
    val resuelta: Boolean = false
)