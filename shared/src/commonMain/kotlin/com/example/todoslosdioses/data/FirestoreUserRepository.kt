package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.*
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.Timestamp
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.getOrElse

private const val USERS_COLLECTION = Collections.USUARIOS

class FirestoreUserRepository : UserRepository {
    private val collection = Firebase.firestore.collection(USERS_COLLECTION)

    override suspend fun createUser(humano: Humano): Result<Humano> {
        return try {
            collection.document(humano.id).set(humano.toDocument())
            Result.success(humano)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en createUser: ${e.message}")
            Result.failure(e)
        }
    }

    // Guarda un lote de humanos en Firestore reutilizando createUser
    override suspend fun crearHumanosEnBaseDatos(
        humanos: List<Humano>,
        concurrenciaMaxima: Int
    ): Result<List<Humano>> = coroutineScope {
        if (humanos.isEmpty()) return@coroutineScope Result.success(emptyList())

        val guardados = mutableListOf<Humano>()
        val errores = mutableListOf<Throwable>()

        humanos.chunked(concurrenciaMaxima).forEach { lote ->
            val resultados = lote.map { humano ->
                async { createUser(humano) }
            }.awaitAll()

            resultados.forEach { res ->
                res.onSuccess { guardados += it }
                    .onFailure { errores += it }
            }
        }

        if (errores.isNotEmpty() && guardados.isEmpty()) {
            Result.failure(errores.first())
        } else {
            if (errores.isNotEmpty()) {
                registrarLog(
                    "FirestoreUserRepo",
                    "Se guardaron ${guardados.size}/${humanos.size} humanos (${errores.size} errores)"
                )
            }
            Result.success(guardados)
        }
    }

    // Devuelve los dioses guardados en FireStore
    override suspend fun getDioses(): Result<List<Dios>> {
        return try {
            val snapshot = collection.get()
            val dioses = snapshot.documents
                .map { doc -> doc.data<UserDocument>().copy(id = doc.id).toDomain() }
                .filterIsInstance<Dios>()
            Result.success(dioses)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getDioses: ${e.message}")
            Result.failure(e)
        }
    }

    // Obtener un usuario por su id
    override suspend fun getUser(id: String): Result<UserBase> {
        return try {
            val documento = collection.document(id).get()
            if (!documento.exists) {
                return Result.failure(IllegalStateException("El usuario no tiene datos en Firestore"))
            }
            Result.success(documento.data<UserDocument>().copy(id = documento.id).toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getUser: ${e.message}")
            Result.failure(e)
        }
    }

    // Devuelve el humano con ese id (reutiliza getUser y comprueba que es humano)
    override suspend fun getHumano(id: String): Result<Humano> {
        val user = getUser(id).getOrElse { return Result.failure(it) }
        return if (user is Humano) {
            Result.success(user)
        } else {
            Result.failure(IllegalStateException("El usuario '$id' no es un humano"))
        }
    }

    // Devuelve un humano aleatorio; si no hay ninguno en Firestore, devuelve null
    override suspend fun getRandomHumano(): Result<Humano?> {
        return try {
            val snapshot = collection.get()
            val humanos = snapshot.documents
                .mapNotNull { doc ->
                    runCatching { doc.data<UserDocument>().copy(id = doc.id).toDomain() }.getOrNull()
                }
                .filterIsInstance<Humano>()

            Result.success(humanos.randomOrNull())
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

    // Devuelve los humanos filtrados por su estado vital
    override suspend fun getHumanosByEstado(estaVivo: Boolean): Result<List<Humano>> {
        return getAllHumanos().map { humanos ->
            humanos.filter { it.estaVivo == estaVivo }
        }
    }

    // Actualiza solo el campo destinoNeto del humano
    override suspend fun actualizarDestino(humanoId: String, destino: Double): Result<Unit> {
        return try {
            collection.document(humanoId).update("destinoNeto" to destino)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en actualizarDestino: ${e.message}")
            Result.failure(e)
        }
    }

    // Marca al humano como muerto en Firestore y registra la fecha de muerte
    override suspend fun matarHumano(humanoId: String): Result<Unit> {
        return try {
            collection.document(humanoId).update(
                "estaVivo" to false,
                "fechaMuerte" to Timestamp.now()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en matarHumano: ${e.message}")
            Result.failure(e)
        }
    }


    // Devuelve los humanos protegidos por el dios indicado
    override suspend fun getHumanosProtegidos(diosId: String): Result<List<Humano>> {
        return try {
            val snapshot = collection.get()
            val humanos = snapshot.documents
                .map { doc -> doc.data<UserDocument>().copy(id = doc.id).toDomain() }
                .filterIsInstance<Humano>()
                .filter { it.diosProtectorId == diosId }
            Result.success(humanos)
        } catch (e: CancellationException) {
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getCaracteristicasDios: ${e.message}")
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
        } catch (e: CancellationException) {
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en updateFotoPerfil: ${e.message}")
            Result.failure(e)
        }
    }
}
