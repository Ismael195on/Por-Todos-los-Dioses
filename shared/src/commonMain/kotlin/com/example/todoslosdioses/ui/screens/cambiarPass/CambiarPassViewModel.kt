package com.example.todoslosdioses.ui.screens.cambiarPass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.auth.FirebaseAuthRepository
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CambiarPassViewModel() : ViewModel() {

    companion object {
        private const val TAG = "TodosLosDioses-CambiarPass"
    }

    private val authRepository = FirebaseAuthRepository()

    private val _oldPass = MutableStateFlow("")
    val oldPass: StateFlow<String> = _oldPass.asStateFlow()

    private val _newPass = MutableStateFlow("")
    val newPass: StateFlow<String> = _newPass.asStateFlow()

    private val _oldPassError = MutableStateFlow<String?>(null)
    val oldPassError: StateFlow<String?> = _oldPassError.asStateFlow()

    private val _newPassError = MutableStateFlow<String?>(null)
    val newPassError: StateFlow<String?> = _newPassError.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _cambiada = MutableStateFlow(false)
    val cambiada: StateFlow<Boolean> = _cambiada.asStateFlow()

    fun onOldPassChange(value: String) {
        _oldPass.value = value
        _oldPassError.value = null
    }

    fun onNewPassChange(value: String) {
        _newPass.value = value
        _newPassError.value = null
    }

    fun cambiarPassword() {
        if (_isSaving.value) return

        val email = Sesion.emailActual
        val oldPass = _oldPass.value
        val newPass = _newPass.value

        var valid = true

        if (email.isNullOrBlank()) {
            _mensaje.value = "No se ha encontrado el correo de la sesión"
            return
        }

        if (oldPass.isEmpty()) {
            _oldPassError.value = "Rellena la contraseña actual"
            valid = false
        }

        if (newPass.isEmpty()) {
            _newPassError.value = "Rellena la nueva contraseña"
            valid = false
        } else if (newPass.length < 6) {
            _newPassError.value = "La contraseña debe tener al menos 6 caracteres"
            valid = false
        }

        if (!valid) {
            registrarLog(TAG, "CAMBIAR PASS: validación fallida")
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            _mensaje.value = null
            _cambiada.value = false

            val result = authRepository.changePassword(email, oldPass, newPass)
            val user = result.user
            if (user == null) {
                _mensaje.value = result.errorMessage ?: "No se pudo cambiar la contraseña"
                _isSaving.value = false
                return@launch
            }

            registrarLog(TAG, "CAMBIAR PASS: contraseña cambiada para uid='${user.localId}'")
            _oldPass.value = ""
            _newPass.value = ""
            _cambiada.value = true
            _mensaje.value = "Contraseña cambiada correctamente"
            _isSaving.value = false
        }
    }
}
