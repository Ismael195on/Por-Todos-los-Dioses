package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.appdata.Usuario
import com.example.todoslosdioses.model.Rol
import com.example.todoslosdioses.registrarLog
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore
import kotlinx.serialization.Serializable

private const val USERS_COLLECTION = Collections.USUARIOS

@Serializable
private data class UsuarioDocument(
    val nombre: String,
    val email: String,
    val rol: String,
    val fotoUrl: String = "",
    val fotoPublicId: String = ""
)

class FirestoreUserRepository : UserRepository {

    private val collection = Firebase.firestore.collection(USERS_COLLECTION)

    override suspend fun createUser(usuario: Usuario): Result<Usuario> {
        return try {
            val document = UsuarioDocument(
                nombre = usuario.nombre.trim(),
                email = usuario.email.trim(),
                rol = usuario.rol.name,
                fotoUrl = usuario.fotoUrl.trim(),
                fotoPublicId = usuario.fotoPublicId.trim()
            )
            val ref = collection.add(document)
            Result.success(
                usuario.copy(
                    uid = ref.id,
                    nombre = document.nombre,
                    email = document.email,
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

    override suspend fun getUserByEmail(email: String): Result<Usuario?> {
        return try {
            val snapshot = collection
                .where { "email" equalTo email.trim() }
                .get()
            val user = snapshot.documents.firstOrNull()?.toUsuario()
            Result.success(user)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getUserByEmail: ${e.message}")
            Result.failure(e)
        }
    }
}

private fun DocumentSnapshot.toUsuario(): Usuario {
    val nombre = readStringField("nombre")
    val email = readStringField("email")
    val rolValue = readStringField("rol")
    val fotoUrl = runCatching { readStringField("fotoUrl") }.getOrDefault("")
    val fotoPublicId = runCatching { readStringField("fotoPublicId") }.getOrDefault("")

    val rol = runCatching { Rol.valueOf(rolValue) }.getOrElse {
        throw IllegalStateException("El campo 'rol' no es válido en el documento '$id'")
    }

    return Usuario(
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
