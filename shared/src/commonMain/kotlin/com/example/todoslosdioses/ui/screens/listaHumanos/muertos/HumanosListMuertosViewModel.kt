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

class HumanosListMuertosViewModel : ViewModel() {
    companion object {
        private const val TAG = "TodosLosDioses-HumanosList-ViewModel"
    }

    private val repository: UserRepository = FirestoreUserRepository()

    private var humanosOriginales: List<Humano> = emptyList()

    private val _humanos = MutableStateFlow<List<Humano>>(emptyList())
    val humanos: StateFlow<List<Humano>> = _humanos.asStateFlow()

    private val _ordenFechaMuerte = MutableStateFlow(OrdenFechaMuerte.ASCENDENTE)
    val ordenFechaMuerte: StateFlow<OrdenFechaMuerte> = _ordenFechaMuerte.asStateFlow()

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
                    humanosOriginales = lista
                    aplicarOrden()
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "CARGAR HUMANOS: error: ${throwable.message}")
                    _error.value = "No se han podido cargar los humanos. Intentalo de nuevo"
                }
            )
            _isLoading.value = false
        }
    }

    fun cambiarOrdenFechaMuerte() {
        _ordenFechaMuerte.value = when (_ordenFechaMuerte.value) {
            OrdenFechaMuerte.ASCENDENTE -> OrdenFechaMuerte.DESCENDENTE
            OrdenFechaMuerte.DESCENDENTE -> OrdenFechaMuerte.ASCENDENTE
        }
        aplicarOrden()
    }

    fun establecerOrdenFechaMuerte(orden: OrdenFechaMuerte) {
        if (_ordenFechaMuerte.value == orden) return
        _ordenFechaMuerte.value = orden
        aplicarOrden()
    }

    private fun aplicarOrden() {
        val comparator = Comparator<Humano> { a, b ->
            val fechaA = a.fechaMuerte
            val fechaB = b.fechaMuerte
            when {
                fechaA == null && fechaB == null -> 0
                fechaA == null -> 1   // Nulos al final
                fechaB == null -> -1
                else -> {
                    val cmpSegundos = fechaA.seconds.compareTo(fechaB.seconds)
                    if (cmpSegundos != 0) cmpSegundos
                    else fechaA.nanoseconds.compareTo(fechaB.nanoseconds)
                }
            }
        }

        val ordenada = when (_ordenFechaMuerte.value) {
            OrdenFechaMuerte.ASCENDENTE -> humanosOriginales.sortedWith(comparator)
            OrdenFechaMuerte.DESCENDENTE -> humanosOriginales.sortedWith(comparator.reversed())
        }

        _humanos.value = ordenada
    }
}
