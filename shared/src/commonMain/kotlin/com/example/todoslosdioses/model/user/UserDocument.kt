package com.example.todoslosdioses.model.user

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class UserDocument(
    @DocumentId val id: String = "",
    val name: String = "",
    val rol: String = _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.HUMANO.firestoreValue,
    val diosProtectorId: String? = null,
    val destinoNeto: Double? = 0.0,
    val fechaMuerte: Timestamp? = null,
    var estaVivo: Boolean? = true,
    val verificado: Boolean = false,
    val fotoUrl: String = "",
    val fotoPublicId: String = "",
    val caracteristicas: Map<String, Any> = emptyMap()
)

// Mappers

fun com.example.todoslosdioses.model.user.UserDocument.toDomain(): com.example.todoslosdioses.model.user.UserBase {
    val stats = _root_ide_package_.com.example.todoslosdioses.model.user.Caracteristicas(
        sabiduria = (caracteristicas[Atributo.SABIDURIA.firestoreValue] as? Number)?.toInt() ?: 0,
        nobleza = (caracteristicas[Atributo.NOBLEZA.firestoreValue] as? Number)?.toInt() ?: 0,
        virtud = (caracteristicas[Atributo.VIRTUD.firestoreValue] as? Number)?.toInt() ?: 0,
        maldad = (caracteristicas[Atributo.MALDAD.firestoreValue] as? Number)?.toInt() ?: 0,
        audacia = (caracteristicas[Atributo.AUDACIA.firestoreValue] as? Number)?.toInt() ?: 0
    )

    return when (_root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.Companion.fromFirestore(rol)) {
        _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.DIOS -> _root_ide_package_.com.example.todoslosdioses.model.user.characters.Dios(
            id = id,
            name = name,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = stats
        )
        _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.HUMANO -> _root_ide_package_.com.example.todoslosdioses.model.user.characters.Humano(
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

fun com.example.todoslosdioses.model.user.UserBase.toDocument(): com.example.todoslosdioses.model.user.UserDocument {
    val statsMap = mapOf<String, Any>(
        Atributo.SABIDURIA.firestoreValue to _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.caracteristicas.sabiduria,
        Atributo.NOBLEZA.firestoreValue to _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.caracteristicas.nobleza,
        Atributo.VIRTUD.firestoreValue to _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.caracteristicas.virtud,
        Atributo.MALDAD.firestoreValue to _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.caracteristicas.maldad,
        Atributo.AUDACIA.firestoreValue to _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.caracteristicas.audacia
    )

    return when (this) {
        is com.example.todoslosdioses.model.user.characters.Dios -> _root_ide_package_.com.example.todoslosdioses.model.user.UserDocument(
            id = id,
            name = name,
            rol = _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.DIOS.firestoreValue,
            diosProtectorId = null,
            destinoNeto = null,
            fechaMuerte = null,
            estaVivo = null,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = statsMap
        )
        is com.example.todoslosdioses.model.user.characters.Humano -> _root_ide_package_.com.example.todoslosdioses.model.user.UserDocument(
            id = id,
            name = name,
            rol = _root_ide_package_.com.example.todoslosdioses.model.user.RolTipo.HUMANO.firestoreValue,
            diosProtectorId = diosProtectorId,
            destinoNeto = destinoNeto,
            fechaMuerte = fechaMuerte,
            estaVivo = estaVivo,
            verificado = verificado,
            fotoUrl = fotoUrl,
            fotoPublicId = fotoPublicId,
            caracteristicas = statsMap
        )
        else -> _root_ide_package_.com.example.todoslosdioses.model.user.UserDocument(
            id = _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.id,
            name = _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.name,
            rol = _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.rol.firestoreValue,
            verificado = _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.verificado,
            fotoUrl = _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.fotoUrl,
            fotoPublicId = _root_ide_package_.com.example.todoslosdioses.model.user.UserBase.fotoPublicId,
            caracteristicas = statsMap
        )
    }
}