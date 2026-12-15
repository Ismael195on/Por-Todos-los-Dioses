package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.appdata.Usuario

interface UserRepository {

    //Crear usuario
    suspend fun createUser(usuario: Usuario): Usuario

    //Obtener usuario por gmail
    suspend fun getUserByEmail(email: String): Usuario?
}
