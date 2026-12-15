package com.example.todoslosdioses.model.appdata.characters

import com.example.todoslosdioses.model.appdata.Caracteristicas
import com.example.todoslosdioses.model.appdata.User
import com.google.firebase.Timestamp

data class Humano(
    override val id: String = "",
    override val name: String = "",
    override val email: String = "",
    override val verificado: Boolean = false,
    override val fotoUrl: String = "",
    override val fotoPublicId: String = "",
    override val caracteristicas: Caracteristicas = Caracteristicas(),
    val diosProtectorId: String = "",
    val destinoNeto: Double = 0.0,
    val fechaMuerte: Timestamp? = null,
    val estaVivo: Boolean = true
) : User() {
    override val rol: String = "humano"
}