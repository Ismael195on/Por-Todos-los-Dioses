package com.example.todoslosdioses.ui.screens.dios.matar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatarViewModel : ViewModel() {
    companion object {
        private const val TAG = "TodosLosDioses-HumanosList-ViewModel"
    }

    private val repository: UserRepository = FirestoreUserRepository()

    private val _humanos = MutableStateFlow<List<Humano>>(emptyList())
    val humanos: StateFlow<List<Humano>> = _humanos.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarHumanos() {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "CARGAR HUMANOS: no hay un dios en la sesion")
            _error.value = "No se ha podido identificar al dios"
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "CARGAR HUMANOS: buscando humanos protegidos de '${dios.id}'")

            repository.getHumanosByEstado(true).fold(
                onSuccess = { lista ->
                    registrarLog(TAG, "CARGAR HUMANOS: ${lista.size} humanos protegidos")
                    _humanos.value = lista
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "CARGAR HUMANOS: error: ${throwable.message}")
                    _error.value = "No se han podido cargar los humanos. Intentalo de nuevo"
                }
            )
            _isLoading.value = false
        }
    }

    fun matarHumano(humanoId: String) {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "MATAR HUMANO: no hay un dios en la sesion")
            _error.value = "No se ha podido identificar al dios"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "MATAR HUMANO: '${dios.id}' intenta matar a '$humanoId'")

            // Ajusta este metodo al nombre real de tu UserRepository (p. ej. matarHumano / actualizarEstadoHumano)
            repository.matarHumano(humanoId).fold(
                onSuccess = {
                    registrarLog(TAG, "MATAR HUMANO: '$humanoId' eliminado")
                    refrescarListaTrasMatar(setOf(humanoId))
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "MATAR HUMANO: error con '$humanoId': ${throwable.message}")
                    _error.value = "No se ha podido matar al humano. Intentalo de nuevo"
                    _isLoading.value = false
                }
            )
        }
    }

    fun matarAleatorios(cantidad: Int) {
        if (cantidad <= 0) return

        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "MATAR ALEATORIOS: no hay un dios en la sesion")
            _error.value = "No se ha podido identificar al dios"
            return
        }

        val objetivos = _humanos.value
            .filter { it.estaVivo }
            .shuffled()
            .take(cantidad)

        if (objetivos.isEmpty()) {
            registrarLog(TAG, "MATAR ALEATORIOS: no hay humanos vivos")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(
                TAG,
                "MATAR ALEATORIOS: '${dios.id}' intenta matar ${objetivos.size} humanos"
            )

            val muertos = mutableSetOf<String>()
            var huboError = false

            for (humano in objetivos) {
                repository.matarHumano(humano.id).fold(
                    onSuccess = {
                        muertos.add(humano.id)
                    },
                    onFailure = { throwable ->
                        huboError = true
                        registrarLog(
                            TAG,
                            "MATAR ALEATORIOS: error con '${humano.id}': ${throwable.message}"
                        )
                    }
                )
            }

            refrescarListaTrasMatar(muertos)

            if (huboError) {
                _error.value = "Algunos humanos no se han podido matar. Intentalo de nuevo"
            }
        }
    }

    private suspend fun refrescarListaTrasMatar(idsEliminados: Set<String>) {
        repository.getHumanosByEstado(true).fold(
            onSuccess = { lista ->
                _humanos.value = lista
            },
            onFailure = {
                // Fallback local si la relectura falla para mantener la UI coherente
                _humanos.value = _humanos.value.map { humano ->
                    if (humano.id in idsEliminados) humano.copy(estaVivo = false) else humano
                }
            }
        )
        _isLoading.value = false
    }
}
