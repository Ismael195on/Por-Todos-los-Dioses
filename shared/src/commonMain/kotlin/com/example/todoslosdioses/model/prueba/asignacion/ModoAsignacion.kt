package com.example.todoslosdioses.model.prueba.asignacion

enum class ModoAsignacion(val firestoreValue: String) {
    PUNTUAL("puntual"),
    VARIOS("varios"),
    TODOS("todos"),
    AFIN("afin");

    companion object {
        fun fromFirestore(value: String?): ModoAsignacion =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: PUNTUAL
    }
}