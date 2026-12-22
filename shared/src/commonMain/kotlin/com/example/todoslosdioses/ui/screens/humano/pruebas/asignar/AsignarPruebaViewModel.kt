package com.example.todoslosdioses.ui.screens.humano.pruebas.asignar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.asignacion.Asignacion
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AsignarPruebaViewModel : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-AsignarPruebas-ViewModel"
    }

    private val repository: PruebaRepository = FirestorePruebaRepository()
    private val userRepository: UserRepository = FirestoreUserRepository()

    private val _pruebas = MutableStateFlow<List<PruebaBase>>(emptyList())
    val pruebas: StateFlow<List<PruebaBase>> = _pruebas.asStateFlow()

    private val _modoSeleccion = MutableStateFlow(false)
    val modoSeleccion: StateFlow<Boolean> = _modoSeleccion.asStateFlow()

    private val _seleccionadas = MutableStateFlow<Set<String>>(emptySet())
    val seleccionadas: StateFlow<Set<String>> = _seleccionadas.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarPruebas() {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "CARGAR: no hay un Dios en la sesión")
            _error.value = "No se ha podido identificar al usuario"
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
                    val validIds = lista.map { it.id }.toSet()
                    _seleccionadas.update { it.intersect(validIds) }
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "CARGAR: error: ${throwable.message}")
                    _error.value = "No se han podido cargar las pruebas. Inténtalo de nuevo"
                }
            )
            _isLoading.value = false
        }
    }

    fun alternarModoSeleccion() {
        val nuevoEstado = !_modoSeleccion.value
        _modoSeleccion.value = nuevoEstado
        if (!nuevoEstado) {
            _seleccionadas.value = emptySet()
        }
    }

    fun toggleSeleccion(pruebaId: String) {
        if (!_modoSeleccion.value) return
        val existe = _pruebas.value.any { it.id == pruebaId }
        if (!existe) return

        _seleccionadas.update { actual ->
            if (pruebaId in actual) actual - pruebaId else actual + pruebaId
        }
    }


    fun limpiarSeleccion() {
        _seleccionadas.value = emptySet()
    }

    fun asignarPruebas(asignacion: Asignacion, pruebaId: String) {
        val idsAAsignar = if (pruebaId in _seleccionadas.value) {
            _seleccionadas.value.toList()
        } else {
            listOf(pruebaId)
        }
        asignarListaPruebas(asignacion, idsAAsignar)
    }

    fun asignarSeleccionadas(asignacion: Asignacion = Asignacion()) {
        val ids = _seleccionadas.value.toList()
        if (ids.isEmpty()) return

        asignarListaPruebas(asignacion, ids)
    }

    fun asignarPruebaATodosLosHumanos(asignacion: Asignacion, pruebaId: String) {
        val idsAAsignar = if (pruebaId in _seleccionadas.value) {
            _seleccionadas.value.toList()
        } else {
            listOf(pruebaId)
        }
        asignarListaPruebasATodosLosHumanos(asignacion, idsAAsignar)
    }

    fun asignarSeleccionadasATodosLosHumanos(asignacion: Asignacion = Asignacion()) {
        val ids = _seleccionadas.value.toList()
        if (ids.isEmpty()) return

        asignarListaPruebasATodosLosHumanos(asignacion, ids)
    }

    private fun asignarListaPruebas(asignacionBase: Asignacion, pruebaIds: List<String>) {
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

            try {
                var huboError = false
                val asignadasOk = mutableSetOf<String>()

                for (pruebaId in pruebaIds) {
                    val humanoResult = userRepository.getHumanosProtegidos(dios.id)
                    val humano = humanoResult.getOrNull().orEmpty().filter { it.estaVivo }.randomOrNull()
                    if (humano == null) {
                        val msg = humanoResult.exceptionOrNull()?.message ?: "sin resultado"
                        registrarLog(TAG, "ASIGNAR: no se encontró humano para '$pruebaId' ($msg)")
                        huboError = true
                        continue
                    }

                    val asignacionActualizada = asignacionBase.copy(humanoId = humano.id)
                    repository.createAsignacion(asignacionActualizada, pruebaId)
                        .onSuccess {
                            registrarLog("Asignacion", "OK: $pruebaId -> ${asignacionActualizada.humanoId}")
                            asignadasOk.add(pruebaId)
                        }
                        .onFailure { throwable ->
                            registrarLog(TAG, "ASIGNAR: error en '$pruebaId': ${throwable.message}")
                            huboError = true
                        }
                }

                _seleccionadas.update { it - asignadasOk }

                if (_seleccionadas.value.isEmpty()) {
                    _modoSeleccion.value = false
                }

                if (huboError) {
                    _error.value = "No se han podido asignar todas las pruebas. Inténtalo de nuevo"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun asignarListaPruebasATodosLosHumanos(
        asignacionBase: Asignacion,
        pruebaIds: List<String>
    ) {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "ASIGNAR TODOS: no hay un Dios en la sesión")
            _error.value = "No se ha podido identificar al usuario"
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val humanosResult = userRepository.getHumanosProtegidos(dios.id)
                val humanos = humanosResult.getOrNull()?.filter { it.estaVivo }
                if (humanos.isNullOrEmpty()) {
                    val msg = humanosResult.exceptionOrNull()?.message ?: "lista vacía"
                    registrarLog(TAG, "ASIGNAR TODOS: no se obtuvieron humanos ($msg)")
                    _error.value = "No se han encontrado humanos para asignar las pruebas"
                    return@launch
                }

                var huboError = false
                val asignadasOk = mutableSetOf<String>()

                for (pruebaId in pruebaIds) {
                    var errorEnEstaPrueba = false

                    for (humano in humanos) {
                        val asignacionActualizada = asignacionBase.copy(humanoId = humano.id)
                        repository.createAsignacion(asignacionActualizada, pruebaId)
                            .onSuccess {
                                registrarLog("Asignacion", "OK (todos): $pruebaId -> ${humano.id}")
                            }
                            .onFailure { throwable ->
                                registrarLog(
                                    TAG,
                                    "ASIGNAR TODOS: error en '$pruebaId' para '${humano.id}': ${throwable.message}"
                                )
                                errorEnEstaPrueba = true
                                huboError = true
                            }
                    }

                    if (!errorEnEstaPrueba) {
                        asignadasOk.add(pruebaId)
                    }
                }

                _seleccionadas.update { it - asignadasOk }

                if (_seleccionadas.value.isEmpty()) {
                    _modoSeleccion.value = false
                }

                if (huboError) {
                    _error.value = "No se han podido asignar todas las pruebas a todos los humanos"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
}
