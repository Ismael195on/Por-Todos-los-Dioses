package com.example.todoslosdioses.ui.screens.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel: ViewModel() {

    companion object{

        private const val TAG = "TodosLosDioses-Registro"

    }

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

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()


    fun iniciarSesion(email: String, pass: String, onExito: () -> Unit) {
        _mensaje.value = ""
        Log.e(TAG, "INICIAR SESION: email = '$email'")

        if (email.isBlank()) {
            Log.w(TAG, "INICIAR SESION: email vacío")
            _email.value = "Rellena el email"
            return
        }

        if (pass.isBlank()) {
            Log.w(TAG, "INICIAR SESION: contraseña vacía")
            _pass.value = "Rellena la contraseña"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val resultado = repository.getUserByEmail(email)

                if (resultado == null) {
                    Log.e(TAG, "INICIAR SESION: no existe usuario con email '$email'")
                    _email.value = "No se encontró ningún usuario con ese email"
                    _mensaje.value = "No se encontró un usuario con ese email"
                    //Ya que Jorge va a hacer cambios voy a esperar para terminar el Login
                } else if (1 == 1//resultado. != pass
                    ) {
                    Log.e(TAG, "INICIAR SESION: contraseña incorrecta para '$email'")
                    _pass.value = "Contraseña incorrecta"
                    _mensaje.value = "Contraseña incorrecta"
                } else {
                    Log.e(TAG, "INICIAR SESION: login correcto: ${resultado.email}")
                    //sesion.usuario = resultado
                    //_usuario.value = resultado
                    onExito()
                }
            } catch (e: Exception) {
                Log.e(TAG, "INICIAR SESION: error", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

}