package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.PruebaDocument
import com.example.todoslosdioses.model.prueba.asignacion.Asignacion
import com.example.todoslosdioses.model.prueba.asignacion.AsignacionDocument
import com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion
import com.example.todoslosdioses.model.prueba.asignacion.toDocument
import com.example.todoslosdioses.model.prueba.asignacion.toDomain
import com.example.todoslosdioses.model.prueba.resultado.Resultado
import com.example.todoslosdioses.model.prueba.resultado.toDocument
import com.example.todoslosdioses.model.prueba.toDocument
import com.example.todoslosdioses.model.prueba.toDomain
import com.example.todoslosdioses.registrarLog
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase

class FirestorePruebaRepository : PruebaRepository {

    private val collection = Firebase.firestore.collection(Collections.PRUEBAS)

    override suspend fun createPrueba(prueba: PruebaBase): Result<PruebaBase> {
        return try {
            collection.document().set(prueba.toDocument())
            Result.success(prueba)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en createUser: ${e.message}")
            Result.failure(e)
        }
    }

    //pruebas/{id}/asignacion/{humanoId} en estado pendiente
    override suspend fun getPruebasPendientes(humanoId: String): Result<List<PruebaBase>> {
        return try {
            val snapshot = collection.get().result.documents
            val pendientes = mutableListOf<PruebaBase>()

            for (doc in snapshot) {
                val asignacionDoc = collection.document(doc.id)
                    .collection(Collections.ASIGNACION)
                    .document(humanoId)
                    .get().result

                //Si no existe, esta prueba no está asignada a este humano
                if (!asignacionDoc.exists()) continue

                val asignacion = asignacionDoc.data
                    .copy(humanoId = asignacionDoc.id)
                    .toDomain()

                if (asignacion.estado == EstadoAsignacion.PENDIENTE) {
                    pendientes.add(doc.data<PruebaDocument>().copy(id = doc.id).toDomain())
                }
            }
            Result.success(pendientes)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en getPruebasPendientes: ${e.message}")
            Result.failure(e)
        }
    }

    //Devuelve una prueba por su id
    override suspend fun getPrueba(pruebaId: String): Result<PruebaBase> {
        return try {
            val doc = collection.document(pruebaId).get()
            if (!doc.exists) {
                return Result.failure(IllegalStateException("No existe la prueba '$pruebaId'"))
            }
            Result.success(doc.data<PruebaDocument>().copy(id = doc.id).toDomain())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en getPrueba: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getPruebaByDiosId(diosId: String): Result<List<PruebaBase>> {
        return try {
            val doc = collection
                .whereEquealTo("diosId", diosId)
            if (!doc.exists) {
                return Result.failure(IllegalStateException("No existen pruebas con el id: '$diosId'"))
            }
            Result.success(doc.data<PruebaDocument>().copy(id = doc.id).toDomain())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en getPrueba: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun createAsignacion(asignacion: Asignacion, pruebaId:String): Result<Asignacion> {
        return try {
            collection.document(pruebaId)
                .collection(Collections.ASIGNACION)
                .document.set(asignacion.toDocument())
            Result.success(asignacion)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestoreUserRepo", "Error en createAsignacion: ${e.message}")
            Result.failure(e)
        }
    }

    //Guarda el resultado y marca la asignación como resuelta
    override suspend fun guardarResultado(pruebaId: String, resultado: Resultado): Result<Unit> {
        return try {
            val pruebaRef = collection.document(pruebaId)

            //pruebas/{id}/resultado/{humanoId} que es la ruta del doc
            pruebaRef.collection(Collections.RESULTADO)
                .document(resultado.humanoId)
                .set(resultado.toDocument())

            //cambiamos el campo estado de la asignación
            pruebaRef.collection(Collections.ASIGNACION)
                .document(resultado.humanoId)
                .update("estado" to EstadoAsignacion.RESUELTA.firestoreValue)

            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en guardarResultado: ${e.message}")
            Result.failure(e)
        }
    }
}