package com.example.todoslosdioses.ui.screens.humano.pruebas.oraculoLibre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.logic.OraculoEleccionLogica.evaluarOraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.resultado.Resultado
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



class OraculoLibreViewModel : ViewModel() {
    private val pruebaRepository: PruebaRepository = FirestorePruebaRepository()
    private val pruebaId: String = ""
    private val humanoId: String = ""


    private val _state = MutableStateFlow(OraculoLibreState())
    val state: StateFlow<OraculoLibreState> = _state.asStateFlow()

    init {
        cargarPrueba()
    }

    fun cargarPrueba() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            pruebaRepository.getPrueba(pruebaId)
                .onSuccess { pruebaBase ->
                    val oraculo = pruebaBase as? OraculoLibre
                    if (oraculo == null) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "La prueba no es de tipo Oráculo Libre."
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                prueba = oraculo,
                                errorMessage = null
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar la prueba."
                        )
                    }
                }
        }
    }

    fun onRespuestaChange(texto: String) {
        _state.update { it.copy(respuestaTexto = texto, errorMessage = null) }
    }

    fun enviarRespuesta() {
        val current = _state.value
        val prueba = current.prueba ?: return
        val textoLimpio = current.respuestaTexto.trim()

        if (textoLimpio.isEmpty()) {
            _state.update { it.copy(errorMessage = "Escribe tu respuesta antes de invocar al oráculo.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, errorMessage = null) }

            val evaluacion = evaluarOraculoLibre(prueba, textoLimpio)

            val resultado = Resultado(
                humanoId = humanoId,
                superada = evaluacion.superada,
                deltaDestino = evaluacion.deltaDestino,
                respuestaTexto = textoLimpio,
                valoracionElegida = evaluacion.porcentajeObtenido,
                opcionElegida = "",
                fechaResolucion = Timestamp.now()
            )

            pruebaRepository.guardarResultado(prueba.id.ifBlank { pruebaId }, resultado)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            evaluacion = evaluacion,
                            resuelta = true
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Error al guardar el resultado."
                        )
                    }
                }
        }
    }
}
