package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.appdata.user.User

interface UserRepository {

    //Crear usuario
    suspend fun createUser(user: User): Result<User>

    //Obtener usuario por gmail
    suspend fun getUserByEmail(email: String): Result<User?>
}
