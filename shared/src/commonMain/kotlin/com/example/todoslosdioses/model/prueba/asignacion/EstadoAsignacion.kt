package com.example.todoslosdioses.model.prueba.asignacion

enum class EstadoAsignacion(val firestoreValue: String) {
    PENDIENTE("pendiente"),
    RESUELTA("resuelta");

    companion object {
        fun fromFirestore(value: String?): com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: PENDIENTE
    }
}