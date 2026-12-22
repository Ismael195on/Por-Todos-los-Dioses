package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion


object OraculoEleccionLogica {

    //Las dos opciones desordenadas, para que la correcta no salga siempre primera
    //Quito las vacias por si es una prueba antigua sin opcionErronea

    fun opcionesDesordenadas(prueba: OraculoEleccion): List<String> {
        return listOf(prueba.opcionCorrecta, prueba.opcionErronea)
            .filter { it.isNotBlank() }
            .shuffled()
    }

    //Se supera si elige la correcta
    fun resolver(prueba: OraculoEleccion, opcionElegida: String): Boolean {
        return opcionElegida == prueba.opcionCorrecta
    }
}