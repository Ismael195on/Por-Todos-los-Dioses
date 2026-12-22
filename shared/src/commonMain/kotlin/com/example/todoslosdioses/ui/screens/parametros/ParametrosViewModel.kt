package com.example.todoslosdioses.ui.screens.parametros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.parametros.FirestoreParametrosRepository
import com.example.todoslosdioses.data.parametros.ParametrosRepository
import com.example.todoslosdioses.model.configuracionparametros.ConfiguracionParametros
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ParametrosViewModel : ViewModel() {
    private val repository: ParametrosRepository = FirestoreParametrosRepository()
    private val diosActual: Dios? = Sesion.usuarioActual as? Dios


    private val _state = MutableStateFlow(ParametrosState(actualizadoPorDiosId = diosActual!!.id))
    val state: StateFlow<ParametrosState> = _state.asStateFlow()

    init {
        observarParametros()
    }

    private fun observarParametros() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.observarParametros().collect { result ->
                result.onSuccess { config ->
                    _state.update {
                        it.copy(
                            id = config.id.ifBlank { "parametros" },
                            destinoMinimoEliseosInput = config.destinoMinimoEliseos.toString(),
                            porcentajePalabrasDefecto = config.porcentajePalabrasDefecto.coerceIn(0.0, 100.0),
                            actualizadoPorDiosId = config.actualizadoPorDiosId,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }.onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Error al cargar los parámetros"
                        )
                    }
                }
            }
        }
    }

    fun onDestinoMinimoChange(value: String) {
        val normalizado = value.replace(',', '.')
        val valido = normalizado.isEmpty() ||
                normalizado == "-" ||
                normalizado == "." ||
                normalizado == "-." ||
                normalizado.toDoubleOrNull() != null

        if (valido) {
            _state.update {
                it.copy(
                    destinoMinimoEliseosInput = normalizado,
                    destinoError = null,
                    saveSuccess = false
                )
            }
        }
    }

    fun onPorcentajePalabrasChange(value: Double) {
        _state.update {
            it.copy(
                porcentajePalabrasDefecto = value.coerceIn(0.0, 100.0),
                saveSuccess = false
            )
        }
    }

    fun guardarParametros() {
        val destino = _state.value.destinoMinimoEliseosInput.toDoubleOrNull()
        if (destino == null || destino.isNaN() || destino.isInfinite()) {
            _state.update {
                it.copy(destinoError = "Introduce un número decimal válido")
            }
            return
        }

        val configActualizada = ConfiguracionParametros(
            id = _state.value.id,
            destinoMinimoEliseos = destino,
            porcentajePalabrasDefecto = _state.value.porcentajePalabrasDefecto.coerceIn(0.0, 100.0),
            actualizadoPorDiosId = diosActual!!.id
        )

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null, saveSuccess = false) }
            repository.guardarParametros(configActualizada)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isSaving = false,
                            saveSuccess = true,
                            actualizadoPorDiosId = diosActual.id
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.message ?: "No se pudieron guardar los parámetros"
                        )
                    }
                }
        }
    }

    fun limpiarMensajes() {
        _state.update { it.copy(errorMessage = null, saveSuccess = false) }
    }
}