package com.example.todoslosdioses.model.appdata.characters

import com.example.todoslosdioses.model.appdata.Caracteristicas
import com.example.todoslosdioses.model.appdata.User

data class Dios(
    override val id: String = "",
    override val name: String = "",
    override val email: String = "",
    override val verificado: Boolean = false,
    override val fotoUrl: String = "",
    override val fotoPublicId: String = "",
    override val caracteristicas: Caracteristicas = Caracteristicas()
) : User() {
    override val rol: String = "dios"
}