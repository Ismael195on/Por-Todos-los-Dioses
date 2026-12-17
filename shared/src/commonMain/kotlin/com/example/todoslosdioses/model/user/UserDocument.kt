package com.example.todoslosdioses.model.user

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.serialization.Serializable

@Serializable
data class UserDocument(
    val id: String = "",
    val name: String = "",
    val rol: String = RolTipo.HUMANO.firestoreValue,
    val diosProtectorId: String? = null,
    val destinoNeto: Double? = 0.0,
    val fechaMuerte: Timestamp? = null,
    var estaVivo: Boolean? = true,
    val verificado: Boolean = false,
    val fotoUrl: String = "",
    val fotoPublicId: String = "",
    val caracteristicas: Map<String, Int> = emptyMap()
)

// Mappers

fun UserDocument.toDomain(): UserBase {
    val stats = Caracteristicas(
        sabiduria = (caracteristicas[Atributo.SABIDURIA.firestoreValue] as? Number)?.toInt() ?: 0,
        nobleza = (caracteristicas[Atributo.NOBLEZA.firestoreValue] as? Number)?.toInt() ?: 0,
        virtud = (caracteristicas[Atributo.VIRTUD.firestoreValue] as? Number)?.toInt() ?: 0,
        maldad = (caracteristicas[Atributo.MALDAD.firestoreValue] as? Number)?.toInt() ?: 0,
        audacia = (caracteristicas[Atributo.AUDACIA.firestoreValue] as? Number)?.toInt() ?: 0
    )

    return when (RolTipo.fromFirestore(rol)) {
        RolTipo.DIOS -> Dios(
            id = id,
            name = name,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = stats
        )
        RolTipo.HUMANO -> Humano(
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

fun UserBase.toDocument(): UserDocument {
    val statsMap = mapOf<String, Int>(
        Atributo.SABIDURIA.firestoreValue to caracteristicas.sabiduria,
        Atributo.NOBLEZA.firestoreValue to caracteristicas.nobleza,
        Atributo.VIRTUD.firestoreValue to caracteristicas.virtud,
        Atributo.MALDAD.firestoreValue to caracteristicas.maldad,
        Atributo.AUDACIA.firestoreValue to caracteristicas.audacia
    )

    return when (this) {
        is Dios -> UserDocument(
            id = id,
            name = name,
            rol = RolTipo.DIOS.firestoreValue,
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
            rol = RolTipo.HUMANO.firestoreValue,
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
            rol = rol.firestoreValue,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = statsMap
        )
    }
}