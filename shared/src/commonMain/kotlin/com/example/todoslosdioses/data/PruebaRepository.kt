package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.asignacion.Asignacion
import com.example.todoslosdioses.model.prueba.resultado.Resultado

interface PruebaRepository {
    //autoexplicatorio
    suspend fun getPruebasPendientes(humanoId: String): Result<List<PruebaBase>>

    /**
     * Función que crear prueba
     */
    suspend fun createPrueba(prueba: PruebaBase): Result<PruebaBase>
    //Una prueba por su id
    suspend fun getPrueba(pruebaId: String): Result<PruebaBase>

    /**
     * Funcion que devulve una(s) prueba(s) en base al diosId
     */
    suspend fun getPruebaByDiosId(diosId: String): Result<List<PruebaBase>>

    suspend fun createAsignacion(asignacion: Asignacion, pruebaId:String): Result<Asignacion>
    //Guarda el resultado y marca la asignación como resuelta
    suspend fun guardarResultado(pruebaId: String, resultado: Resultado): Result<Unit>
}