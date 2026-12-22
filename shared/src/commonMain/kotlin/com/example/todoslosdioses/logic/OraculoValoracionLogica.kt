package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion
import com.example.todoslosdioses.model.user.characters.Humano
import kotlin.math.abs

object OraculoValoracionLogica {

    private const val DIFERENCIA_MAXIMA = 1

    fun resolver(prueba: OraculoValoracion, humano: Humano, valoracion: Int): Boolean {
        val valor = humano.caracteristicas.getValorAtributo(prueba.atributo)
        //le pongo abs que devuelve el valor absoluto, le quita el signo
        return abs(valoracion - valor) <= DIFERENCIA_MAXIMA
    }
}
