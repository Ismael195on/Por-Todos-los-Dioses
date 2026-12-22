package com.example.todoslosdioses.model

enum class Atributo(val firestoreValue: String, val etiqueta: String) {
    SABIDURIA("sabiduria", "Sabiduria"),
    NOBLEZA("nobleza", "Nobleza"),
    VIRTUD("virtud", "Virtud"),
    MALDAD("maldad", "Maldad"),
    AUDACIA("audacia", "Audacia");

    companion object {
        fun fromFirestore(value: String?): Atributo =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: SABIDURIA
    }
}