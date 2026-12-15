package com.example.todoslosdioses.model.appdata.firestoreDocuments

import com.example.todoslosdioses.model.appdata.Caracteristicas
import com.example.todoslosdioses.model.appdata.User
import com.example.todoslosdioses.model.appdata.characters.Dios
import com.example.todoslosdioses.model.appdata.characters.Humano
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class UserDocument(
    @DocumentId val id: String = "",
    val name: String = "",
    val rol: String = "humano",
    val diosProtectorId: String? = null,
    val destinoNeto: Double? = 0.0,
    val fechaMuerte: Timestamp? = null,
    val estaVivo: Boolean? = true,
    val verificado: Boolean = false,
    val fotoUrl: String = "",
    val fotoPublicId: String = "",
    val caracteristicas: Map<String, Int> = emptyMap()
)

// Mappers

fun UserDocument.toDomain(): User {
    val stats = Caracteristicas(
        sabiduria = caracteristicas["sabiduria"] ?: 0,
        nobleza = caracteristicas["nobleza"] ?: 0,
        virtud = caracteristicas["virtud"] ?: 0,
        maldad = caracteristicas["maldad"] ?: 0,
        audacia = caracteristicas["audacia"] ?: 0
    )

    return when (rol) {
        "dios" -> Dios(
            id = id,
            name = name,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = stats
        )
        else -> Humano(
            id = id,
            name = name,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = stats,
            diosProtectorId = diosProtectorId.orEmpty(),
            destinoNeto = destinoNeto ?: 0.0,
            fechaMuerte = fechaMuerte,
            estaVivo = estaVivo ?: true
        )
    }
}

fun User.toDocument(): UserDocument {
    val statsMap = mapOf(
        "sabiduria" to caracteristicas.sabiduria,
        "nobleza" to caracteristicas.nobleza,
        "virtud" to caracteristicas.virtud,
        "maldad" to caracteristicas.maldad,
        "audacia" to caracteristicas.audacia
    )

    return when (this) {
        is Dios -> UserDocument(
            id = id,
            name = name,
            rol = "dios",
            diosProtectorId = null,
            destinoNeto = null,
            fechaMuerte = null,
            estaVivo = null,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = statsMap
        )
        is Humano -> UserDocument(
            id = id,
            name = name,
            rol = "humano",
            diosProtectorId = diosProtectorId,
            destinoNeto = destinoNeto,
            fechaMuerte = fechaMuerte,
            estaVivo = estaVivo,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = statsMap
        )
        else -> UserDocument(
            id = id,
            name = name,
            rol = rol,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = statsMap
        )
    }
}