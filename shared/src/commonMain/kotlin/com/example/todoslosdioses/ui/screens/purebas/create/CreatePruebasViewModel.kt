package com.example.todoslosdioses.ui.screens.purebas.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.prueba.PruebaTipo
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CreatePruebasViewModel(
    private val repo: PruebaRepository = FirestorePruebaRepository(),
    private val repoUser: UserRepository = FirestoreUserRepository()
) : ViewModel() {
    companion object {
        private const val TAG = "TodosLosDioses-CreatePruebas-ViewModel"
    }

    private val _state = MutableStateFlow(CrearPruebasFormState())
    val state: StateFlow<CrearPruebasFormState> = _state.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso.asStateFlow()

    fun onTipoSeleccionado(tipo: PruebaTipo) {
        _state.update { actual ->
            val esOraculo = tipo != PruebaTipo.PUNTUAL
            actual.copy(
                tipoSeleccionado = tipo,
                pasoActualIndex = 0,
                descripcion = if (tipo == PruebaTipo.PUNTUAL) actual.descripcion else "",
                dificultadPorcentaje = if (tipo == PruebaTipo.PUNTUAL) actual.dificultadPorcentaje else 50f,
                enunciadoPregunta = if (esOraculo) actual.enunciadoPregunta else "",
                palabrasClaveTexto = if (tipo == PruebaTipo.ORACULO_LIBRE) actual.palabrasClaveTexto else ""
            )
        }
    }

    fun onDescripcionChange(valor: String) {
        _state.update { it.copy(descripcion = valor) }
    }

    fun onEnunciadoPreguntaChange(valor: String) {
        _state.update { it.copy(enunciadoPregunta = valor) }
    }

    fun onPalabrasClaveChange(valor: String) {
        _state.update { it.copy(palabrasClaveTexto = valor) }
    }

    fun onAtributoSeleccionado(atributo: Atributo) {
        _state.update { it.copy(atributoSeleccionado = atributo) }
    }

    fun onDificultadChange(valor: Float) {
        _state.update { it.copy(dificultadPorcentaje = valor.coerceIn(1f, 100f)) }
    }

    fun onDestinoChange(valor: String) {
        _state.update { it.copy(destinoPuntos = valor.filter { ch -> ch.isDigit() }) }
    }

    fun onOpcionCorrectaChange(valor: String) {
        _state.update { it.copy(opcionCorrecta = valor) }
    }

    fun onOpcionErroneaChange(valor: String) {
        _state.update { it.copy(opcionErronea = valor) }
    }

    fun onPorcentajePalabrasChange(valor: Double) {
        _state.update { it.copy( porcentajePalabrasMinimo = valor )}
    }

    fun onValoracionObjetivoChange(valor: Double) {
        _state.update { it.copy(valoracionObjetivo = valor) }
    }

    fun onSiguiente() {
        val actual = _state.value
        if (!actual.puedeAvanzar || _isLoading.value) return

        if (actual.pasoActual == PasoFormulario.RESUMEN) {
            guardarPrueba()
        } else {
            val siguiente = (actual.pasoActualIndex + 1).coerceAtMost(actual.pasos.lastIndex)
            _state.update { it.copy(pasoActualIndex = siguiente) }
        }
    }

    fun onAtras() {
        if (_isLoading.value) return
        val index = _state.value.pasoActualIndex
        if (index > 0) {
            _state.update { it.copy(pasoActualIndex = index - 1) }
        }
    }

    fun limpiarError() {
        _error.value = null
    }

    fun resetear() {
        _isLoading.value = false
        _error.value = null
        _guardadoExitoso.value = false
        _state.value = CrearPruebasFormState()
    }

    fun guardarPrueba() {
        if (_isLoading.value) return

        val dios = Sesion.usuarioActual as? Dios
        if (dios == null) {
            registrarLog(TAG, "CREAR PRUEBA: no hay un dios en la sesion")
            _error.value = "No se ha podido identificar al dios"
            _isLoading.value = false
            return
        }

        val actual = _state.value
        val palabrasClave = actual.palabrasClaveTexto
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val diosId = repoUser.getUser(dios.id).getOrNull()?.id
            if (diosId == null) {
                _error.value = "No se pudo obtener el usuario actual"
                _isLoading.value = false
                return@launch
            }

            val prueba = actual.toPruebaBase(
                diosId = diosId,
                palabrasClave = palabrasClave
            )

            repo.createPrueba(prueba)
                .onSuccess {
                    _guardadoExitoso.value = true
                }
                .onFailure { e ->
                    _error.value = e.message ?: "No se pudo guardar la prueba en Firestore"
                }

            _isLoading.value = false
        }
    }
}
