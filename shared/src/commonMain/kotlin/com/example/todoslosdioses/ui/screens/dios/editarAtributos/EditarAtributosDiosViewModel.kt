package com.example.todoslosdioses.ui.screens.dios.editarAtributos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.Caracteristicas
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EditarAtributosDiosViewModel: ViewModel() {
    companion object {
        private const val TAG = "TodosLosDioses-EditarAtributosDios-ViewModel"
    }

    private val repository: UserRepository = FirestoreUserRepository()

    private val _caracteristicas = MutableStateFlow<Caracteristicas>(Caracteristicas())
    val caracteristicas: StateFlow<Caracteristicas> = _caracteristicas.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarAtributos() {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "CARGAR ATRIBUTOS DIOS: no hay un dios en la sesion")
            _error.value = "No se ha podido identificar al dios"
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "CARGAR ATRIBUTOS DIOS: buscando atributos de tu dios")

            repository.getCaracteristicasDios(dios.id).fold(
                onSuccess = { lista ->
                    registrarLog(TAG, "CARGAR ATRIBUTOS: dios con atributos: ${_caracteristicas}")
                    _caracteristicas.value = lista
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "CARGAR ATRIBUTOS: error: ${throwable.message} with DiosId: ${dios.id}")
                    _error.value = "No se han podido cargar los atributos del dios. Intentalo de nuevo"
                }
            )
            _isLoading.value = false
        }
    }

    fun updateAtributo(atributo: Atributo, nuevoValor: Int) {
        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "UPDATE ATRIBUTOS DIOS: no hay un dios en la sesion")
            _error.value = "No se ha podido identificar al dios"
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "UPDATE ATRIBUTOS DIOS: actualizando atributos de tu dios")

            repository.updateCaracteristicaDios(dios.id, atributo, nuevoValor).fold(
                onSuccess = {
                    val actualizadas = _caracteristicas.value.conValorAtributo(atributo, nuevoValor)
                    _caracteristicas.value = actualizadas
                    registrarLog(TAG, "UPDATE ATRIBUTO: dios con atributos: $actualizadas")
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "UPDATE ATRIBUTO: error: ${throwable.message}")
                    _error.value = "No se han podido actualizar el atributo del dios. Intentalo de nuevo"
                }
            )

            _isLoading.value = false
        }
    }
}