package com.example.todoslosdioses.ui.screens.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.Rol
import com.example.todoslosdioses.model.appdata.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val repository: UserRepository = FirestoreUserRepository()
) : ViewModel() {

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _rol = MutableStateFlow(Rol.HUMANO)
    val rol: StateFlow<Rol> = _rol.asStateFlow()

    private val _fotoUrl = MutableStateFlow("")
    val fotoUrl: StateFlow<String> = _fotoUrl.asStateFlow()

    private val _fotoPublicId = MutableStateFlow("")
    val fotoPublicId: StateFlow<String> = _fotoPublicId.asStateFlow()

    private val _nombreError = MutableStateFlow<String?>(null)
    val nombreError: StateFlow<String?> = _nombreError.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _registrado = MutableStateFlow(false)
    val registrado: StateFlow<Boolean> = _registrado.asStateFlow()

    fun onNombreChange(value: String) {
        _nombre.value = value
        _nombreError.value = null
    }

    fun onEmailChange(value: String) {
        _email.value = value
        _emailError.value = null
    }

    fun onRolChange(value: Rol) {
        _rol.value = value
    }

    fun onFotoUrlChange(value: String) {
        _fotoUrl.value = value
    }

    fun onFotoPublicIdChange(value: String) {
        _fotoPublicId.value = value
    }

    fun clearMensaje() {
        _mensaje.value = null
    }

    fun registrar() {
        if (_isSaving.value) return

        val nombre = _nombre.value.trim()
        val email = _email.value.trim()
        val fotoUrl = _fotoUrl.value.trim()
        val fotoPublicId = _fotoPublicId.value.trim()

        var valid = true

        if (nombre.isEmpty()) {
            _nombreError.value = "El nombre es obligatorio"
            valid = false
        }

        if (email.isEmpty()) {
            _emailError.value = "El email es obligatorio"
            valid = false
        } else if (!isValidEmail(email)) {
            _emailError.value = "El email no tiene un formato válido"
            valid = false
        }

        if (!valid) return

        viewModelScope.launch {
            _isSaving.value = true
            _mensaje.value = null
            _registrado.value = false

            val existente = repository.getUserByEmail(email)
            val usuarioExistente = existente.getOrNull()
            if (existente.isFailure) {
                _mensaje.value = mapError(existente.exceptionOrNull())
                _isSaving.value = false
                return@launch
            }

            if (usuarioExistente != null) {
                _emailError.value = "Ya existe una cuenta con ese email"
                _isSaving.value = false
                return@launch
            }

            val result = repository.createUser(
                Usuario(
                    nombre = nombre,
                    email = email,
                    rol = _rol.value,
                    fotoUrl = fotoUrl,
                    fotoPublicId = fotoPublicId
                )
            )

            result.fold(
                onSuccess = {
                    _nombre.value = ""
                    _email.value = ""
                    _rol.value = Rol.HUMANO
                    _fotoUrl.value = ""
                    _fotoPublicId.value = ""
                    _registrado.value = true
                    _mensaje.value = "Cuenta creada correctamente"
                },
                onFailure = { throwable ->
                    _mensaje.value = mapError(throwable)
                }
            )

            _isSaving.value = false
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }

    private fun mapError(throwable: Throwable?): String {
        val message = throwable?.message.orEmpty()
        return when {
            message.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Permiso denegado. Revisa las reglas de Firestore."
            message.contains("UNAVAILABLE", ignoreCase = true) ||
                message.contains("NETWORK", ignoreCase = true) ||
                message.contains("Unable to resolve host", ignoreCase = true) ->
                "Error de conexión. Comprueba tu red e inténtalo de nuevo."
            message.contains("FAILED_PRECONDITION", ignoreCase = true) ->
                "Firestore no está configurado correctamente."
            message.isNotBlank() -> "Error: $message"
            else -> "Ha ocurrido un error inesperado."
        }
    }
}
