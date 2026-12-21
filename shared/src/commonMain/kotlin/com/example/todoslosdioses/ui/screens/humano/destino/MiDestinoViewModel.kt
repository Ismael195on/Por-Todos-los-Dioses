package com.example.todoslosdioses.ui.screens.humano.destino

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MiDestinoViewModel : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-MiDestino-ViewModel"
    }

    private val userRepository: UserRepository = FirestoreUserRepository()

    private val _humano = MutableStateFlow<Humano?>(null)
    val humano: StateFlow<Humano?> = _humano.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarHumano() {
        val humanoSesion = Sesion.usuarioActual as? Humano
        if (humanoSesion == null) {
            registrarLog(TAG, "CARGAR: no hay un humano en la sesión")
            _error.value = "No se ha podido identificar al humano"
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            registrarLog(TAG, "CARGAR: leyendo el humano '${humanoSesion.id}'")

            //Lo leo de Firestore y no de la Sesion para que el destino este al dia, ya que puede haber hecho una prueba y no lo refrescamos
            userRepository.getHumano(humanoSesion.id).fold(
                onSuccess = { humano ->
                    registrarLog(TAG, "CARGAR: destino ${humano.destinoNeto}")
                    _humano.value = humano
                    Sesion.usuarioActual = humano
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "CARGAR: error: ${throwable.message}")
                    _error.value = "No se han podido cargar tus datos. Inténtalo de nuevo"
                }
            )
            _isLoading.value = false
        }
    }
}
