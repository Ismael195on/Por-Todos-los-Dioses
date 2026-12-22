package com.example.todoslosdioses.ui.screens.parametros

data class ParametrosState(
    val id: String = "parametros",
    val destinoMinimoEliseosInput: String = "0.0",
    val porcentajePalabrasDefecto: Double = 0.0,
    val actualizadoPorDiosId: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,
    val destinoError: String? = null
)
