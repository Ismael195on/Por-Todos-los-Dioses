package com.example.todoslosdioses.ui.screens.listaHumanos.muertos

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

class HumanosListMuertosViewModel: ViewModel() {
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

            repository.getHumanosByEstado(false).fold(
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
}