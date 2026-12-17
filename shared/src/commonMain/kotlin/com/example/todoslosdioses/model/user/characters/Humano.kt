package com.example.todoslosdioses.model.user.characters

import com.example.todoslosdioses.model.user.Caracteristicas
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.model.user.UserBase
import dev.gitlive.firebase.firestore.Timestamp

data class Humano(
    override val id: String = "",
    override val name: String = "",
    override val verificado: Boolean = false,
    override val fotoUrl: String = "",
    override val fotoPublicId: String = "",
    override val caracteristicas: Caracteristicas = Caracteristicas(),
    val diosProtectorId: String = "",
    val destinoNeto: Double = 0.0,
    val fechaMuerte: Timestamp? = null,
    val estaVivo: Boolean = true
) : UserBase() {
    override val rol: RolTipo = RolTipo.HUMANO
}
