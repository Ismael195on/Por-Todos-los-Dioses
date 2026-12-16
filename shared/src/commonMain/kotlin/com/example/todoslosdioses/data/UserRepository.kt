package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.user.UserBase
import com.google.firebase.firestore.auth.User

interface UserRepository {

    //Crear usuario
    suspend fun createUser(user: UserBase): Result<UserBase>
}
