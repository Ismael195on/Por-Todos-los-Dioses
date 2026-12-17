package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.model.user.*
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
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

            val dioses = snapshot.documents
                .filter { doc ->
                    val rol = runCatching { doc.get<String>("rol") }.getOrDefault("")
                    RolTipo.fromFirestore(rol) == RolTipo.DIOS
                }
                .map { doc -> doc.toDios() }

            Result.success(dioses)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en getDioses: ${e.message}")
            Result.failure(e)
        }
    }
}

private fun DocumentSnapshot.toUsuario(): Humano {
    val nombre = readStringField("name")
    val rol = RolTipo.fromFirestore(readStringField("rol"))
    if (rol != RolTipo.HUMANO) {
        throw IllegalStateException("El documento '$id' no es un humano")
    }

    val fotoUrl = runCatching { readStringField("fotoUrl") }.getOrDefault("")
    val fotoPublicId = runCatching { readStringField("fotoPublicId") }.getOrDefault("")
    val diosProtectorId = runCatching { readStringField("diosProtectorId") }.getOrDefault("")
    val verificado = runCatching { get<Boolean>("verificado") }.getOrDefault(false)
    val destinoNeto = runCatching { get<Double>("destinoNeto") }.getOrDefault(0.0)
    val estaVivo = runCatching { get<Boolean>("estaVivo") }.getOrDefault(true)
    val stats = runCatching { get<Map<String, Int>>("caracteristicas") }.getOrDefault(emptyMap())

    return Humano(
        id = id,
        name = nombre,
        verificado = false,
        fotoUrl = fotoUrl,
        fotoPublicId = fotoPublicId,
        caracteristicas = Caracteristicas(
            sabiduria = stats[Atributo.SABIDURIA.firestoreValue] ?: 0,
            nobleza = stats[Atributo.NOBLEZA.firestoreValue] ?: 0,
            virtud = stats[Atributo.VIRTUD.firestoreValue] ?: 0,
            maldad = stats[Atributo.MALDAD.firestoreValue] ?: 0,
            audacia = stats[Atributo.AUDACIA.firestoreValue] ?: 0
        ),
        diosProtectorId = diosProtectorId,
        destinoNeto = destinoNeto,
        estaVivo = estaVivo
    )
}

//Conversor a "Dios"
private fun DocumentSnapshot.toDios(): Dios {
    val nombre = readStringField("name")
    val fotoUrl = runCatching { readStringField("fotoUrl") }.getOrDefault("")
    val fotoPublicId = runCatching { readStringField("fotoPublicId") }.getOrDefault("")
    val verificado = runCatching { get<Boolean>("verificado") }.getOrDefault(true)
    val stats = runCatching { get<Map<String, Int>>("caracteristicas") }.getOrDefault(emptyMap())

    return Dios(
        id = id,
        name = nombre,
        verificado = verificado,
        fotoUrl = fotoUrl,
        fotoPublicId = fotoPublicId,
        caracteristicas = Caracteristicas(
            sabiduria = stats[Atributo.SABIDURIA.firestoreValue] ?: 0,
            nobleza = stats[Atributo.NOBLEZA.firestoreValue] ?: 0,
            virtud = stats[Atributo.VIRTUD.firestoreValue] ?: 0,
            maldad = stats[Atributo.MALDAD.firestoreValue] ?: 0,
            audacia = stats[Atributo.AUDACIA.firestoreValue] ?: 0
        )
    )
}

private fun DocumentSnapshot.readStringField(field: String): String {
    return runCatching { get<String>(field) }.getOrElse {
        throw IllegalStateException("El campo '$field' falta o no es texto válido en el documento '$id'")
    }
}
