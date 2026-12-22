package com.example.todoslosdioses.data.parametros

import com.example.todoslosdioses.model.configuracionparametros.ConfiguracionParametros
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore

class FirestoreParametrosRepository : ParametrosRepository {
    private val firestore: FirebaseFirestore = Firebase.firestore
    private val collectionName: String = "configuracion"

    private companion object {
        const val DEFAULT_DOC_ID = "parametros"
        const val FIELD_DESTINO_MINIMO = "destinoMinimoEliseos"
        const val FIELD_PORCENTAJE_PALABRAS = "porcentajePalabrasDefecto"
        const val FIELD_ACTUALIZADO_POR = "actualizadoPorDiosId"
    }

    override fun observarParametros(id: String): Flow<Result<ConfiguracionParametros>> {
        val docId = id.ifBlank { DEFAULT_DOC_ID }
        val docRef = firestore.collection(collectionName).document(docId)

        return docRef.snapshots
            .map { snapshot ->
                if (!snapshot.exists) {
                    Result.success(ConfiguracionParametros(id = docId))
                } else {
                    val destinoMinimo = snapshot.getDoubleOrDefault(FIELD_DESTINO_MINIMO, 0.0)
                    val porcentajePalabras = snapshot.getDoubleOrDefault(FIELD_PORCENTAJE_PALABRAS, 0.0)
                    val actualizadoPor = snapshot.getStringOrDefault(FIELD_ACTUALIZADO_POR, "")

                    Result.success(
                        ConfiguracionParametros(
                            id = snapshot.id.ifBlank { docId },
                            destinoMinimoEliseos = destinoMinimo,
                            porcentajePalabrasDefecto = porcentajePalabras,
                            actualizadoPorDiosId = actualizadoPor
                        )
                    )
                }
            }
            .catch { error ->
                emit(Result.failure(error))
            }
    }

    override suspend fun guardarParametros(parametros: ConfiguracionParametros): Result<Unit> {
        return runCatching {
            val docId = parametros.id.ifBlank { DEFAULT_DOC_ID }
            val docRef = firestore.collection(collectionName).document(docId)

            val payload = mapOf(
                FIELD_DESTINO_MINIMO to parametros.destinoMinimoEliseos,
                FIELD_PORCENTAJE_PALABRAS to parametros.porcentajePalabrasDefecto,
                FIELD_ACTUALIZADO_POR to parametros.actualizadoPorDiosId
            )

            docRef.set(payload, merge = true)
        }
    }

    private fun DocumentSnapshot.getDoubleOrDefault(
        field: String,
        default: Double
    ): Double = runCatching {
        when (val raw = get<Any?>(field)) {
            is Double -> raw
            is Float -> raw.toDouble()
            is Long -> raw.toDouble()
            is Int -> raw.toDouble()
            is Number -> raw.toDouble()
            else -> default
        }
    }.getOrDefault(default)

    private fun DocumentSnapshot.getStringOrDefault(
        field: String,
        default: String
    ): String = runCatching {
        get<String?>(field) ?: default
    }.getOrDefault(default)
}