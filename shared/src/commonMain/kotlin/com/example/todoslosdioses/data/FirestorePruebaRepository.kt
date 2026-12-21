package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.PruebaDocument
import com.example.todoslosdioses.model.prueba.asignacion.Asignacion
import com.example.todoslosdioses.model.prueba.asignacion.EstadoAsignacion
import com.example.todoslosdioses.model.prueba.asignacion.toDocument
import com.example.todoslosdioses.model.prueba.asignacion.toDomain
import com.example.todoslosdioses.model.prueba.resultado.Resultado
import com.example.todoslosdioses.model.prueba.resultado.toDocument
import com.example.todoslosdioses.model.prueba.toDocument
import com.example.todoslosdioses.model.prueba.toDomain
import com.example.todoslosdioses.registrarLog
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.CancellationException

class FirestorePruebaRepository : PruebaRepository {

    private val firestore = Firebase.firestore
    private val collection = firestore.collection(Collections.PRUEBAS)

    override suspend fun createPrueba(prueba: PruebaBase): Result<PruebaBase> {
        return try {
            val docRef = if (prueba.id.isBlank()) collection.document else collection.document(prueba.id)
            val documentData = prueba.toDocument().copy(id = docRef.id)
            docRef.set(documentData)
            Result.success(documentData.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en createPrueba: ${e.message}")
            Result.failure(e)
        }
    }


    // pruebas/{id}/asignacion/{humanoId} en estado pendiente
    override suspend fun getPruebasPendientes(humanoId: String): Result<List<PruebaBase>> {
        return try {
            val snapshot = collection.get()
            val pendientes = mutableListOf<PruebaBase>()

            for (doc in snapshot.documents) {
                val asignacionDoc = collection.document(doc.id)
                    .collection(Collections.ASIGNACION)
                    .document(humanoId)
                    .get()

                if (!asignacionDoc.exists) continue

                val asignacion = asignacionDoc.data<com.example.todoslosdioses.model.prueba.asignacion.AsignacionDocument>()
                    .copy(humanoId = asignacionDoc.id)
                    .toDomain()

                if (asignacion.estado == EstadoAsignacion.PENDIENTE) {
                    val prueba = doc.data<PruebaDocument>()
                        .copy(id = doc.id)
                        .toDomain()
                    pendientes.add(prueba)
                }
            }
            Result.success(pendientes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en getPruebasPendientes: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getPrueba(pruebaId: String): Result<PruebaBase> {
        return try {
            val doc = collection.document(pruebaId).get()
            if (!doc.exists) {
                return Result.failure(IllegalStateException("No existe la prueba '$pruebaId'"))
            }
            val prueba = doc.data<PruebaDocument>()
                .copy(id = doc.id)
                .toDomain()

            Result.success(prueba)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en getPrueba: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getPruebaByDiosId(diosId: String): Result<List<PruebaBase>> {
        return try {
            val snapshot = collection.get()
            val pruebas = snapshot.documents
                .map { doc -> doc.data<PruebaDocument>().copy(id = doc.id).toDomain() }
                .filter { it.diosId == diosId }
            Result.success(pruebas)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en getPruebaByDiosId: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun createAsignacion(asignacion: Asignacion, pruebaId: String): Result<Asignacion> {
        if (pruebaId.isBlank()) {
            val error = IllegalArgumentException("pruebaId no puede estar vacío")
            registrarLog("FirestorePruebaRepo", "Error en createAsignacion: ${error.message}")
            return Result.failure(error)
        }

        if (asignacion.humanoId.isBlank()) {
            val error = IllegalArgumentException("asignacion.humanoId no puede estar vacío")
            registrarLog("FirestorePruebaRepo", "Error en createAsignacion: ${error.message}")
            return Result.failure(error)
        }

        return try {
            collection.document(pruebaId)
                .collection(Collections.ASIGNACION)
                .document(asignacion.humanoId)
                .set(asignacion.toDocument())

            Result.success(asignacion)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en createAsignacion: ${e.message}")
            Result.failure(e)
        }
    }

    // Guarda el resultado y marca la asignación como resuelta de forma atómica
    override suspend fun guardarResultado(pruebaId: String, resultado: Resultado): Result<Unit> {
        return try {
            val pruebaRef = collection.document(pruebaId)
            val resultadoRef = pruebaRef.collection(Collections.RESULTADO).document(resultado.humanoId)
            val asignacionRef = pruebaRef.collection(Collections.ASIGNACION).document(resultado.humanoId)

            firestore.batch().apply {
                set(resultadoRef, resultado.toDocument())
                update(asignacionRef, "estado" to EstadoAsignacion.RESUELTA.firestoreValue)
            }.commit()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            registrarLog("FirestorePruebaRepo", "Error en guardarResultado: ${e.message}")
            Result.failure(e)
        }
    }
}
