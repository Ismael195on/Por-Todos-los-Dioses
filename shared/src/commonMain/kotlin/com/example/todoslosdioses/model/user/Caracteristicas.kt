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
        fun aleatorias(): com.example.todoslosdioses.model.user.Caracteristicas {
            return _root_ide_package_.com.example.todoslosdioses.model.user.Caracteristicas(
                sabiduria = (1..5).random(),
                nobleza = (1..5).random(),
                virtud = (1..5).random(),
                maldad = (1..5).random(),
                audacia = (1..5).random()
            )
        }
    }

    fun getValorAtributo(atributo: Atributo): Int = when (atributo) {
        Atributo.SABIDURIA -> sabiduria
        Atributo.NOBLEZA -> nobleza
        Atributo.VIRTUD -> virtud
        Atributo.MALDAD -> maldad
        Atributo.AUDACIA -> audacia
    }
}