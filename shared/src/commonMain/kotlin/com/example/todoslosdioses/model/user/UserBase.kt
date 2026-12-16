package com.example.todoslosdioses.model.user

abstract class UserBase {
    abstract val id: String
    abstract val name: String
    abstract val rol: com.example.todoslosdioses.model.user.RolTipo
    abstract val verificado: Boolean
    abstract val fotoUrl: String
    abstract val fotoPublicId: String
    abstract val caracteristicas: com.example.todoslosdioses.model.user.Caracteristicas
}