package com.example.todoslosdioses.model.user

enum class RolTipo(val firestoreValue: String) {
    HUMANO("humano"),
    DIOS("dios");

    companion object {
        fun fromFirestore(value: String?): RolTipo =
            entries.find { it.firestoreValue.equals(value, ignoreCase = true) } ?: HUMANO
    }
}