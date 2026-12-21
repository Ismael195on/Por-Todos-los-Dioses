package com.example.todoslosdioses.model.user

abstract class UserBase {
    abstract val id: String
    abstract val name: String
    abstract val rol: RolTipo
    abstract val verificado: Boolean
    abstract var fotoUrl: String
    abstract val fotoPublicId: String
    abstract val caracteristicas: Caracteristicas
}