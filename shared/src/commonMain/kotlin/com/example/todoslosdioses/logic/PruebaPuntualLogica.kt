package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.user.characters.Humano
import kotlin.math.pow
import kotlin.random.Random

object PruebaPuntualLogica {
    private const val FACTOR = 0.9
    // Formula: P = 1 - (1 - facilidad) * 0.9^atributo
    fun calcularProbabilidad(valorAtributo: Int, dificultadPorcentaje: Double): Double {
        val facilidad = (100.0 - dificultadPorcentaje) / 100.0
        return 1 - (1 - facilidad) * FACTOR.pow(valorAtributo)
    }

    fun resolver(prueba: PruebaPuntual, humano: Humano): Boolean {
        val valor = humano.caracteristicas.getValorAtributo(prueba.atributo)
        val probabilidad = calcularProbabilidad(valor, prueba.dificultadPorcentaje)
        return Random.nextDouble() < probabilidad
    }
}