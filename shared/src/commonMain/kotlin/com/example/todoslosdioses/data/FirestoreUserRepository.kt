package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.*
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlin.getOrElse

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

    //Obtener un usuario por su id
    override suspend fun getUser(id: String): Result<UserBase> {
        return try {
            val documento = collection.document(id).get()
            if (!documento.exists) {
                return Result.failure(IllegalStateException("El usuario no tiene datos en Firestore"))
            }
            Result.success(documento.data<UserDocument>().copy(id = documento.id).toDomain())
            //Mismas excepciones
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getUser: ${e.message}")
            Result.failure(e)
        }
    }

    //Devuelve el humano con ese id (reutiliza getUser y comprueba que es humano)
    override suspend fun getHumano(id: String): Result<Humano> {
        val user = getUser(id).getOrElse { return Result.failure(it) }
        return if (user is Humano) {
            Result.success(user)
        } else {
            Result.failure(IllegalStateException("El usuario '$id' no es un humano"))
        }
    }

    // Devuelve un humano aleatorio; si no hay ninguno en Firestore, devuelve un humano por defecto
    override suspend fun getRandomHumano(): Result<Humano?> {
        return try {
            val snapshot = collection.get()
            val humanos = snapshot.documents
                .mapNotNull { doc ->
                    runCatching { doc.data<UserDocument>().copy(id = doc.id).toDomain() }.getOrNull()
                }
                .filterIsInstance<Humano>()

            val seleccionado = humanos.randomOrNull()  // crearHumanoPorDefecto()
            Result.success(seleccionado)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getRandomHumano: ${e.message}")
            Result.failure(e)
        }
    }

    // Devuelve todos los humanos guardados en Firestore
    override suspend fun getAllHumanos(): Result<List<Humano>> {
        return try {
            val snapshot = collection.get()
            val humanos = snapshot.documents
                .mapNotNull { doc ->
                    runCatching { doc.data<UserDocument>().copy(id = doc.id).toDomain() }.getOrNull()
                }
                .filterIsInstance<Humano>()
            Result.success(humanos)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getAllHumanos: ${e.message}")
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

    //Devuelve los humanos protegidos por el dios indicado
    override suspend fun getHumanosProtegidos(diosId: String): Result<List<Humano>> {
        return try {
            val snapshot = collection.get()
            val humanos = snapshot.documents
                .map { doc -> doc.data<UserDocument>().copy(id = doc.id).toDomain() }
                .filterIsInstance<Humano>()
                .filter { it.diosProtectorId == diosId }
            Result.success(humanos)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getHumanosProtegidos: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getCaracteristicasDios(diosId: String): Result<Caracteristicas> {
        return try {
            val snapshot = getUser(diosId).getOrElse { return Result.failure(it) }

            Result.success(snapshot.caracteristicas)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getHumanosProtegidos: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun updateCaracteristicaDios(
        diosId: String,
        atributo: Atributo,
        nuevoValor: Int
    ): Result<Unit> {
        return try {
            val campo = "caracteristicas.${atributo.firestoreValue}"
            collection.document(diosId)
                .update(campo to nuevoValor)
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en updateCaracteristicaDios: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun updateFotoPerfil(userId: String, fotoUrl: String): Result<Unit> {
        return try {
            collection.document(userId).update("fotoUrl" to fotoUrl)
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en updateFotoPerfil: ${e.message}")
            Result.failure(e)
        }
    }
}
