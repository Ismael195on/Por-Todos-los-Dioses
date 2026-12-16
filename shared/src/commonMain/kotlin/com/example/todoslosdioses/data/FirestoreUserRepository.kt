package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.user.UserBase
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.model.user.*
import com.example.todoslosdioses.registrarLog
import com.google.firebase.firestore.auth.User
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore

private const val USERS_COLLECTION = Collections.USUARIOS

class FirestoreUserRepository : UserRepository {
    private val collection = Firebase.firestore.collection(USERS_COLLECTION)

    @OptIn(ExperimentalStdlibApi::class)
    override suspend fun createUser(user: UserBase): Result<UserDocument> {
        return try {
            val document = UserBase.toDocument(user)
            val ref = collection.add(document)
            Result.success(
                user.copy(
                    uid = ref.id,
                    nombre = document.name,
                    fotoUrl = document.fotoUrl,
                    fotoPublicId = document.fotoPublicId
                )
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en createUser: ${e.message}")
            Result.failure(e)
        }
    }
}

private fun DocumentSnapshot.toUsuario(): UserBase {
    val nombre = readStringField("nombre")
    val email = readStringField("email")
    val rolValue = readStringField("rol")
    val fotoUrl = runCatching { readStringField("fotoUrl") }.getOrDefault("")
    val fotoPublicId = runCatching { readStringField("fotoPublicId") }.getOrDefault("")

    val rol = runCatching { _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.valueOf(rolValue) }.getOrElse {
        throw IllegalStateException("El campo 'rol' no es válido en el documento '$id'")
    }

    return User(
        uid = id,
        nombre = nombre,
        email = email,
        rol = rol,
        fotoUrl = fotoUrl,
        fotoPublicId = fotoPublicId
    )
}

private fun DocumentSnapshot.readStringField(field: String): String {
    return runCatching { get<String>(field) }.getOrElse {
        throw IllegalStateException("El campo '$field' falta o no es texto válido en el documento '$id'")
    }
}
