package com.example.todoslosdioses.model.prueba

enum class PruebaTipo(val firestoreValue: String) {
    PUNTUAL("puntual"),
    ORACULO_LIBRE("oraculo_libre"),
    ORACULO_VALORACION("oraculo_valoracion"),
    ORACULO_ELECCION("oraculo_eleccion");

    companion object {
        fun fromFirestore(value: String?): com.example.todoslosdioses.model.prueba.PruebaTipo =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: PUNTUAL
    }
}