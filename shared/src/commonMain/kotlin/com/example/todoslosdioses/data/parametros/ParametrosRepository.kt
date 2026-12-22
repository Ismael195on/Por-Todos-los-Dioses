package com.example.todoslosdioses.data.parametros

import com.example.todoslosdioses.model.configuracionparametros.ConfiguracionParametros
import kotlinx.coroutines.flow.Flow

interface ParametrosRepository {
    fun observarParametros(id: String = "parametros"): Flow<Result<ConfiguracionParametros>>
    suspend fun guardarParametros(parametros: ConfiguracionParametros): Result<Unit>
}