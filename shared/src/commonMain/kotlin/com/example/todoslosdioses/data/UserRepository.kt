package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.user.UserBase
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano

interface UserRepository {
    //Crear usuario
    suspend fun createUser(humano: Humano): Result<Humano>
    suspend fun getDioses() : Result<List<Dios>>
    //Obtener un usuario (humano o dios) por su id
    suspend fun getUser(id: String): Result<UserBase>
}

