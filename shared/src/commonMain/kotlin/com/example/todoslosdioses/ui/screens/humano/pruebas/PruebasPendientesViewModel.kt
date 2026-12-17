package com.example.todoslosdioses.ui.screens.humano.pruebas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PruebasPendientesViewModel : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-Pendientes-ViewModel"
    }

    private val repository: PruebaRepository = FirestorePruebaRepository()

    private val _pruebas = MutableStateFlow<List<PruebaBase>>(emptyList())
    val pruebas: StateFlow<List<PruebaBase>> = _pruebas.asStateFlow()

    //Empieza en true para que no se vea "no hay pruebas" antes de cargar
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarPruebas() {
        val humano = Sesion.usuarioActual as? Humano
        if (humano == null) {
            registrarLog(TAG, "CARGAR: no hay un humano en la sesión")
            _error.value = "No se ha podido identificar al humano"
            _isLoading.value = false
            return
        }
        val humanoId = humano.id

        //LAUNCH DEL VIEWMODEL AQUI
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "CARGAR: buscando pruebas pendientes de '$humanoId'")

            repository.getPruebasPendientes(humanoId).fold(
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
}