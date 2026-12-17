package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.user.*
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore

private const val USERS_COLLECTION = Collections.USUARIOS

class FirestoreUserRepository : UserRepository {
    private val collection = Firebase.firestore.collection(USERS_COLLECTION)

    override suspend fun createUser(humano: Humano): Result<Humano> {
        return try {
            collection.document(humano.id).set(humano.toDocument())
            Result.success(humano)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en createUser: ${e.message}")
            Result.failure(e)
        }
    }

    //Devuelve los dioses guardados en FireStore
    override suspend fun getDioses(): Result<List<Dios>> {
        return try {
            val snapshot = collection.get()
            //Aqui usamos el UserDocument y filtramos por rol
            val dioses = snapshot.documents
                .map { doc -> doc.data<UserDocument>().copy(id = doc.id).toDomain() }
                .filterIsInstance<Dios>()
            Result.success(dioses)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getDioses: ${e.message}")
            Result.failure(e)
        }
    }

    //Devuelve el humano con ese id
    override suspend fun getHumano(id: String): Result<Humano> {
        return try {
            val doc = collection.document(id).get()
            if (!doc.exists) {
                return Result.failure(IllegalStateException("No existe el usuario '$id'"))
            }
            //Igual que en getDioses: UserDocument y luego al dominio
            val user = doc.data<UserDocument>().copy(id = doc.id).toDomain()
            if (user is Humano) {
                Result.success(user)
            } else {
                Result.failure(IllegalStateException("El usuario '$id' no es un humano"))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getHumano: ${e.message}")
            Result.failure(e)
        }
    }

    //Actualiza solo el campo destinoNeto del humano
    override suspend fun actualizarDestino(humanoId: String, destino: Double): Result<Unit> {
        return try {
            collection.document(humanoId).update("destinoNeto" to destino)
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en actualizarDestino: ${e.message}")
            Result.failure(e)
        }
    }
}

