package com.example.todoslosdioses.model.appdata

abstract class User {
    abstract val id: String
    abstract val name: String
    abstract val email: String
    abstract val rol: String
    abstract val verificado: Boolean
    abstract val fotoUrl: String
    abstract val fotoPublicId: String
    abstract val caracteristicas: Caracteristicas
}