package com.example.todoslosdioses.model.appdata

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

    fun getValorAtributo(atributo: Atributo): Int {
        return when (atributo) {
            Atributo.SABIDURIA -> sabiduria
            Atributo.NOBLEZA -> nobleza
            Atributo.VIRTUD -> virtud
            Atributo.MALDAD -> maldad
            Atributo.AUDACIA -> audacia
        }
    }
}
