package com.example.todoslosdioses.model.appdata

import com.example.todoslosdioses.model.Rol
import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: Rol = Rol.HUMANO,
    val fotoUrl: String = "", //Para Cloudinary
    val fotoPublicId: String = ""
)
