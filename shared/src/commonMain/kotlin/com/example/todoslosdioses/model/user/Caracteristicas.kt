package com.example.todoslosdioses.model.user

import com.example.todoslosdioses.model.Atributo
import kotlinx.serialization.Serializable

@Serializable
data class Caracteristicas(
    val sabiduria: Int = 0,
    val nobleza: Int = 0,
    val virtud: Int = 0,
    val maldad: Int = 0,
    val audacia: Int = 0
) {
    companion object {
        fun aleatorias(): Caracteristicas = Caracteristicas(
            sabiduria = (1..5).random(),
            nobleza = (1..5).random(),
            virtud = (1..5).random(),
            maldad = (1..5).random(),
            audacia = (1..5).random()
        )
    }

    fun getValorAtributo(atributo: Atributo): Int = when (atributo) {
        Atributo.SABIDURIA -> sabiduria
        Atributo.NOBLEZA -> nobleza
        Atributo.VIRTUD -> virtud
        Atributo.MALDAD -> maldad
        Atributo.AUDACIA -> audacia
    }

    fun conValorAtributo(atributo: Atributo, valor: Int): Caracteristicas = when (atributo) {
        Atributo.SABIDURIA -> copy(sabiduria = valor)
        Atributo.NOBLEZA -> copy(nobleza = valor)
        Atributo.VIRTUD -> copy(virtud = valor)
        Atributo.MALDAD -> copy(maldad = valor)
        Atributo.AUDACIA -> copy(audacia = valor)
    }

    fun toEntries(): List<Pair<Atributo, Int>> =
        Atributo.entries.map { it to getValorAtributo(it) }
}
