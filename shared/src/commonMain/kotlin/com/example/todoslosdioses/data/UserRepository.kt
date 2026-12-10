package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.appdata.Usuario

interface UserRepository {
    suspend fun createUser(usuario: Usuario): Result<Usuario>
    suspend fun getUserByEmail(email: String): Result<Usuario?>
}
