package com.example.todoslosdioses.model.user.characters

import com.example.todoslosdioses.model.user.Caracteristicas
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.model.user.UserBase
import com.google.firebase.Timestamp

data class Humano(
    override val id: String = "",
    override val name: String = "",
    override val verificado: Boolean = false,
    override val fotoUrl: String = "",
    override val fotoPublicId: String = "",
    override val caracteristicas: com.example.todoslosdioses.model.user.Caracteristicas = _root_ide_package_.com.example.todoslosdioses.model.user.Caracteristicas(),
    val diosProtectorId: String = "",
    val destinoNeto: Double = 0.0,
    val fechaMuerte: Timestamp? = null,
    val estaVivo: Boolean = true
) : com.example.todoslosdioses.model.user.UserBase() {
    override val rol: com.example.todoslosdioses.model.user.RolTipo = _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.HUMANO
}