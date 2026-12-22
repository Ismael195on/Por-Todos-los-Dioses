package com.example.todoslosdioses.ui.screens.humano.resolver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.logic.OraculoEleccionLogica
import com.example.todoslosdioses.logic.OraculoLibreLogica
import com.example.todoslosdioses.logic.OraculoValoracionLogica
import com.example.todoslosdioses.logic.PruebaPuntualLogica
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.resultado.Resultado
import com.example.todoslosdioses.model.prueba.tipo.OraculoEleccion
import com.example.todoslosdioses.model.prueba.tipo.OraculoLibre
import com.example.todoslosdioses.model.prueba.tipo.OraculoValoracion
import com.example.todoslosdioses.model.prueba.tipo.PruebaPuntual
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import dev.gitlive.firebase.firestore.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

//viewModel para resolver cualquier tipo de prueba
class ResolverPruebaViewModel : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-Resolver-ViewModel"
    }

    private val pruebaRepository: PruebaRepository = FirestorePruebaRepository()
    private val userRepository: UserRepository = FirestoreUserRepository()

    //La prueba la ha dejado la lista de pendientes en la Sesion antes de navegar
    private val _prueba = MutableStateFlow<PruebaBase?>(Sesion.pruebaSeleccionada)
    val prueba: StateFlow<PruebaBase?> = _prueba.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    //null = todavia no se ha resuelto
    private val _resultado = MutableStateFlow<Resultado?>(null)
    val resultado: StateFlow<Resultado?> = _resultado.asStateFlow()

    //Humano de la sesion; si no hay, deja el error puesto y devuelve null
    private fun humanoActual(): Humano? {
        val humano = Sesion.usuarioActual as? Humano
        if (humano == null) {
            _error.value = "No se ha podido identificar al humano"
        }
        return humano
    }


    fun resolverPuntual() {
        val prueba = _prueba.value as? PruebaPuntual ?: return
        val humano = humanoActual() ?: return

        val superada = PruebaPuntualLogica.resolver(prueba, humano)
        registrarLog(TAG, "PUNTUAL: superada = $superada")

        guardarResultado(prueba, humano.id, Resultado(humanoId = humano.id, superada = superada))
    }

    fun resolverEleccion(opcionElegida: String) {
        val prueba = _prueba.value as? OraculoEleccion ?: return
        val humano = humanoActual() ?: return

        val superada = OraculoEleccionLogica.resolver(prueba, opcionElegida)
        registrarLog(TAG, "ELECCION: elegida '$opcionElegida', superada = $superada")

        guardarResultado(
            prueba,
            humano.id,
            Resultado(humanoId = humano.id, superada = superada, opcionElegida = opcionElegida)
        )
    }

    fun resolverLibre(respuesta: String) {
        val prueba = _prueba.value as? OraculoLibre ?: return
        val humano = humanoActual() ?: return

        val superada = OraculoLibreLogica.resolver(prueba, respuesta)
        registrarLog(TAG, "LIBRE: superada = $superada")

        guardarResultado(
            prueba,
            humano.id,
            Resultado(humanoId = humano.id, superada = superada, respuestaTexto = respuesta.trim())
        )
    }

    fun resolverValoracion(valoracion: Int) {
        val prueba = _prueba.value as? OraculoValoracion ?: return
        val humano = humanoActual() ?: return

        val superada = OraculoValoracionLogica.resolver(prueba, humano, valoracion)
        registrarLog(TAG, "VALORACION: elegida $valoracion, superada = $superada")

        guardarResultado(
            prueba,
            humano.id,
            Resultado(
                humanoId = humano.id,
                superada = superada,
                valoracionElegida = valoracion.toDouble()
            )
        )
    }

    //Comun a todas las pruebas: calcula lo que gana/pierde, guarda el resultado y actualiza el destino
    //Los oraculos le pasaran el resultado con respuestaTexto, valoracionElegida u opcionElegida rellenos
    private fun guardarResultado(prueba: PruebaBase, humanoId: String, resultadoBase: Resultado) {
        //Si ya esta guardando o ya se resolvio, no hacemos nada
        if (_guardando.value || _resultado.value != null) return

        viewModelScope.launch {
            _guardando.value = true
            _error.value = null

            //fallo en negativo (-destino)
            val delta = if (resultadoBase.superada) prueba.destinoAcierto else prueba.destinoFallo
            val resultado = resultadoBase.copy(
                deltaDestino = delta,
                fechaResolucion = Timestamp.now()
            )

            //leemos el humano de Firestore y no de la Sesion
            val humanoActual = userRepository.getHumano(humanoId).getOrElse { throwable ->
                registrarLog(TAG, "GUARDAR: error leyendo el humano: ${throwable.message}")
                _error.value = "No se ha podido guardar el resultado. Inténtalo de nuevo"
                _guardando.value = false
                return@launch
            }
            val nuevoDestino = humanoActual.destinoNeto + delta

            pruebaRepository.guardarResultado(prueba.id, resultado).onFailure { throwable ->
                registrarLog(TAG, "GUARDAR: error guardando el resultado: ${throwable.message}")
                _error.value = "No se ha podido guardar el resultado. Inténtalo de nuevo"
                _guardando.value = false
                return@launch
            }

            userRepository.actualizarDestino(humanoId, nuevoDestino).fold(
                onSuccess = {
                    registrarLog(TAG, "GUARDAR: destino $nuevoDestino (delta $delta)")
                    //Actualizamos la Sesion
                    Sesion.usuarioActual = humanoActual.copy(destinoNeto = nuevoDestino)
                    //Lo dejamos limpio
                    Sesion.pruebaSeleccionada = null
                    _resultado.value = resultado
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "GUARDAR: error actualizando el destino: ${throwable.message}")
                    _error.value = "No se ha podido actualizar tu destino. Inténtalo de nuevo"
                }
            )
            _guardando.value = false
        }
    }
}