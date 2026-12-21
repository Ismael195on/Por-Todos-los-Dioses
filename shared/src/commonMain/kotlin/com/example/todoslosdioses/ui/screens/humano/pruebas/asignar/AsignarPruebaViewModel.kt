package com.example.todoslosdioses.ui.screens.humano.pruebas.asignar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.asignacion.Asignacion
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsignarPruebaViewModel: ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-AsignarPruebas-ViewModel"
    }

    private val repository: PruebaRepository = FirestorePruebaRepository()
    private val userRepository: UserRepository = FirestoreUserRepository()

    private val _pruebas = MutableStateFlow<List<PruebaBase>>(emptyList())
    val pruebas: StateFlow<List<PruebaBase>> = _pruebas.asStateFlow()

    //Empieza en true para que no se vea "no hay pruebas" antes de cargar
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarPruebas() {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "CARGAR: no hay un humano en la sesión")
            _error.value = "No se ha podido identificar al humano"
            _isLoading.value = false
            return
        }
        val diosId = dios.id

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "CARGAR: buscando pruebas pendientes de '$diosId'")

            repository.getPruebaByDiosId(diosId).fold(
                onSuccess = { lista ->
                    registrarLog(TAG, "CARGAR: ${lista.size} pruebas pendientes")
                    _pruebas.value = lista
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "CARGAR: error: ${throwable.message}")
                    _error.value = "No se han podido cargar las pruebas. Inténtalo de nuevo"
                }
            )
            _isLoading.value = false
        }
    }

    fun asignarPruebas(asignacion: Asignacion, pruebaId: String) {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "ASIGNAR: no hay un Dios en la sesión")
            _error.value = "No se ha podido identificar al usuario"
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "ASIGNAR: buscando pruebas pendientes de '${dios.id}'")

            try {
                val humanoResult = userRepository.getRandomHumano()
                val humano = humanoResult.getOrNull()
                if (humano == null) {
                    val msg = humanoResult.exceptionOrNull()?.message ?: "sin resultado"
                    registrarLog(TAG, "ASIGNAR: no se encontró humano ($msg)")
                    _error.value = "No se ha podido asignar la prueba. Inténtalo de nuevo"
                    return@launch
                }

                registrarLog(TAG, "ASIGNAR: asignando a '${humano.id}'")
                val asignacionActualizada = asignacion.copy(humanoId = humano.id)

                repository.createAsignacion(asignacionActualizada, pruebaId)
                    .onSuccess {
                        registrarLog("Asignacion", "OK: ${asignacionActualizada.humanoId}")
                    }
                    .onFailure { throwable ->
                        registrarLog(TAG, "ASIGNAR: error: ${throwable.message}")
                        _error.value = "No se ha podido asignar la prueba. Inténtalo de nuevo"
                    }
            } finally {
                _isLoading.value = false
            }
        }
    }

}