package com.example.todoslosdioses.model

enum class Atributo(val firestoreValue: String) {
    SABIDURIA("sabiduria"),
    NOBLEZA("nobleza"),
    VIRTUD("virtud"),
    MALDAD("maldad"),
    AUDACIA("audacia");

    companion object {
        fun fromFirestore(value: String?): Atributo =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: SABIDURIA
    }
}