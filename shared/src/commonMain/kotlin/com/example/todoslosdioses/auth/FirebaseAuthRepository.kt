package com.example.todoslosdioses.auth

import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class FirebaseAuthRepository(
    private val apiKey: String = FirebaseConfig.apiKey
) {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                }
            )
        }
    }

    suspend fun loginWithEmail(email: String, password: String): AuthResult {
        return authenticate("accounts:signInWithPassword", email, password)
    }

    suspend fun registerWithEmail(email: String, password: String): AuthResult {
        return authenticate("accounts:signUp", email, password)
    }

    suspend fun changePassword(email: String, oldPassword: String, newPassword: String): AuthResult {
        val login = authenticate("accounts:signInWithPassword", email, oldPassword)
        val user = login.user ?: return login

        return try {
            val response: HttpResponse = client.post("$BASE_URL/accounts:update?key=$apiKey") {
                contentType(ContentType.Application.Json)
                setBody(
                    UpdatePasswordRequest(
                        idToken = user.idToken,
                        password = newPassword
                    )
                )
            }

            if (response.status.isSuccess()) {
                val body: AuthResponse = response.body()
                AuthResult(
                    user = AuthUser(
                        email = body.email,
                        localId = body.localId,
                        idToken = body.idToken
                    )
                )
            } else {
                val errorBody: FirebaseErrorResponse = response.body()
                AuthResult(errorMessage = mapError(errorBody.error?.message))
            }
        } catch (e: Exception) {
            AuthResult(errorMessage = "No se pudo conectar con Firebase. Revisa la conexión. \nError: ${e}.")
        }
    }

    private suspend fun authenticate(
        endpoint: String,
        email: String,
        password: String
    ): AuthResult {
        return try {
            val response: HttpResponse = client.post("$BASE_URL/$endpoint?key=$apiKey") {
                contentType(ContentType.Application.Json)
                setBody(AuthRequest(email = email, password = password))
            }

            if (response.status.isSuccess()) {
                val body: AuthResponse = response.body()
                AuthResult(
                    user = AuthUser(
                        email = body.email,
                        localId = body.localId,
                        idToken = body.idToken
                    )
                )
            } else {
                val errorBody: FirebaseErrorResponse = response.body()
                AuthResult(errorMessage = mapError(errorBody.error?.message))
            }
        } catch (e: Exception) {
            AuthResult(errorMessage = "No se pudo conectar con Firebase. Revisa la conexión. \nError: ${e}.")
        }
    }

    private fun mapError(message: String?): String {
        return when {
            message.isNullOrBlank() -> "No se pudo completar la operación."
            message.startsWith("EMAIL_EXISTS") -> "El correo ya está registrado."
            message.startsWith("OPERATION_NOT_ALLOWED") -> "El inicio de sesión por correo no está habilitado."
            message.startsWith("TOO_MANY_ATTEMPTS_TRY_LATER") -> "Demasiados intentos. Prueba más tarde."
            message.startsWith("INVALID_EMAIL") -> "El correo no es válido."
            message.startsWith("INVALID_LOGIN_CREDENTIALS") ||
                    message.startsWith("EMAIL_NOT_FOUND") ||
                    message.startsWith("INVALID_PASSWORD") -> "Correo o contraseña incorrectos."

            message.startsWith("USER_DISABLED") -> "La cuenta está deshabilitada."
            message.startsWith("WEAK_PASSWORD") -> "La contraseña es demasiado débil (mínimo 6 caracteres)."
            message.startsWith("MISSING_PASSWORD") -> "Debes introducir una contraseña."
            else -> "Error de autenticación: $message"
        }
    }

    companion object {
        private const val BASE_URL = "https://identitytoolkit.googleapis.com/v1"
    }
}
