package com.example.todoslosdioses.model.prueba



enum class PruebaTipo(val firestoreValue: String, val title: String, val subtitle: String) {
    PUNTUAL(
        "puntual",
        "Prueba puntual",
        "Evalúa un atributo frente a una dificultad"
    ),
    ORACULO_LIBRE(
        "oraculo_libre",
        "Oráculo: Respuesta libre",
        "Pregunta abierta validada por palabras clave"
    ),
    ORACULO_VALORACION(
        "oraculo_valoracion",
        "Oráculo: Valoración (1-5)",
        "El humano puntúa de 1 a 5"
    ),
    ORACULO_ELECCION(
        "oraculo_eleccion",
        "Oráculo: Elección (50%)",
        "Pregunta binaria ligada a un atributo"
    );

    companion object {
        fun fromFirestore(value: String?): PruebaTipo =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: PUNTUAL
    }
}