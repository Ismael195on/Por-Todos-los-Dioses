package com.example.todoslosdioses.ui.screens.humano.muerto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.data.parametros.FirestoreParametrosRepository
import com.example.todoslosdioses.data.parametros.ParametrosRepository
import com.example.todoslosdioses.logic.DestinoLogica
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

//Todo lo que enseña la pantalla, junto
data class ResumenVida(
    val humano: Humano,
    val nombreDios: String,
    val fotoDios: String,
    val alEliseo: Boolean
)

class ResumenVidaViewModel : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-ResumenVida-ViewModel"
    }

    private val userRepository: UserRepository = FirestoreUserRepository()
    private val parametrosRepository: ParametrosRepository = FirestoreParametrosRepository()

    private val _resumen = MutableStateFlow<ResumenVida?>(null)
    val resumen: StateFlow<ResumenVida?> = _resumen.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarResumen() {
        val humano = Sesion.usuarioActual as? Humano ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val dios = userRepository.getUser(humano.diosProtectorId).getOrNull()

            //observarParametros es de la C10: si un dios cambia el mínimo, esto se vuelve a ejecutar
            parametrosRepository.observarParametros().collect { result ->
                result.onSuccess { parametros ->
                    _resumen.value = ResumenVida(
                        humano = humano,
                        nombreDios = dios?.name ?: "Desconocido",
                        fotoDios = dios?.fotoUrl.orEmpty(),
                        alEliseo = DestinoLogica.alEliseo(
                            humano.destinoNeto,
                            parametros.destinoMinimoEliseos
                        )
                    )
                }.onFailure { throwable ->
                    registrarLog(TAG, "CARGAR: error: ${throwable.message}")
                    _error.value = "No se ha podido cargar tu resumen. Inténtalo de nuevo"
                }
                _isLoading.value = false
            }
        }
    }
}