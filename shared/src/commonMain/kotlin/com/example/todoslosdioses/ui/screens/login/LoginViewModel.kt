package com.example.todoslosdioses.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.auth.FirebaseAuthRepository
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.user.UserBase
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel() : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-Login"
    }

    private val authRepository = FirebaseAuthRepository()
    private val repository: UserRepository = FirestoreUserRepository()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _pass = MutableStateFlow("")
    val pass: StateFlow<String> = _pass.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passError = MutableStateFlow<String?>(null)
    val passError: StateFlow<String?> = _passError.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _logueado = MutableStateFlow(false)
    val logueado: StateFlow<Boolean> = _logueado.asStateFlow()

    private val _usuario = MutableStateFlow<UserBase?>(null)
    val usuario: StateFlow<UserBase?> = _usuario.asStateFlow()

    fun onEmailChange(value: String) {
        _email.value = value
        _emailError.value = null
    }

    fun onPassChange(value: String) {
        _pass.value = value
        _passError.value = null
    }

    fun clearMensaje() {
        _mensaje.value = null
    }

    fun iniciarSesion() {
        if (_isSaving.value) return

        val email = _email.value.trim()
        val pass = _pass.value.trim()

        registrarLog(TAG, "INICIAR SESION: iniciando login con email = '$email'")

        var valid = true

        if (email.isEmpty()) {
            _emailError.value = "Rellena el email"
            valid = false
        } else if (!isValidEmail(email)) {
            _emailError.value = "El email no tiene un formato válido"
            valid = false
        }

        if (pass.isEmpty()) {
            _passError.value = "Rellena la contraseña"
            valid = false
        }

        if (!valid) {
            registrarLog(
                TAG,
                "INICIAR SESION: validación fallida (email='${_emailError.value}', pass='${_passError.value}')"
            )
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            _mensaje.value = null
            _logueado.value = false
            _usuario.value = null

            val auth = authRepository.loginWithEmail(email, pass)
            val authUser = auth.user
            if (authUser == null) {
                registrarLog(TAG, "INICIAR SESION: error en Auth: ${auth.errorMessage}")
                _mensaje.value = auth.errorMessage
                _isSaving.value = false
                return@launch
            }

            val result = repository.getUser(authUser.localId)
            val usuarioCargado = result.getOrNull()
            if (usuarioCargado == null) {
                registrarLog(TAG, "INICIAR SESION: no se encontró el usuario en Firestore")
                _mensaje.value = "No se han podido cargar tus datos"
                _isSaving.value = false
                return@launch
            }
            _usuario.value = usuarioCargado
            Sesion.usuarioActual = usuarioCargado
            Sesion.emailActual = authUser.email

            registrarLog(TAG, "INICIAR SESION: login correcto para uid='${authUser.localId}'")
            _pass.value = ""
            _logueado.value = true
            _mensaje.value = "Sesión iniciada correctamente"
            _isSaving.value = false
        }
    }

    //verificar que el email es valido
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }
}
