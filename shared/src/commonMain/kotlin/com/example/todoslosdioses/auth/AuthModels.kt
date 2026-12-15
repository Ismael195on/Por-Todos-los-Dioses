package com.example.todoslosdioses.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@kotlinx.serialization.Serializable
data class AuthRequest(
    val email: String,
    val password: String,
    val returnSecureToken: Boolean = true
)

@kotlinx.serialization.Serializable
data class AuthResponse(
    val idToken: String = "",
    val email: String = "",
    val refreshToken: String = "",
    val expiresIn: String = "",
    val localId: String = "",
    val registered: Boolean = false
)

@kotlinx.serialization.Serializable
data class FirebaseErrorResponse(
    val error: FirebaseError? = null
)

@kotlinx.serialization.Serializable
data class FirebaseError(
    val code: Int = 0,
    val message: String = "",
    @SerialName("errors")
    val details: List<FirebaseErrorDetail> = emptyList()
)

@Serializable
data class FirebaseErrorDetail(
    val message: String = "",
    val domain: String = "",
    val reason: String = ""
)

data class AuthResult(
    val user: AuthUser? = null,
    val errorMessage: String? = null
)

data class AuthUser(
    val email: String,
    val localId: String,
    val idToken: String
)