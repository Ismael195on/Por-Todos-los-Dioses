package com.example.todoslosdioses.ui.screens.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.user.RolTipo
import com.example.todoslosdioses.auth.FirebaseAuthRepository
import com.example.todoslosdioses.model.user.Caracteristicas
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.registrarLog
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.todoslosdioses.logic.asignarDiosAleatorio
import com.example.todoslosdioses.data.cloudinary.CloudinaryConfig

class RegistroViewModel() : ViewModel() {

    companion object {

        //Mínimo de caracteres de la contraseña
        private const val MIN_PASSWORD_LENGTH = 6

        //TAG DEL VIEWMODEL
        private const val TAG = "TodosLosDioses-Registro"
    }

    private val repository: UserRepository = FirestoreUserRepository()
    private val authRepository = FirebaseAuthRepository()
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _pass = MutableStateFlow("")
    val pass: StateFlow<String> = _pass.asStateFlow()

    //Rol siempre se va a quedar como Humano, no te da la opcion en la screen para escoger

    private val _rol = MutableStateFlow(RolTipo.HUMANO)
    val rol: StateFlow<RolTipo> = _rol.asStateFlow()

    private val _fotoUrl = MutableStateFlow(CloudinaryConfig.SAMPLE_IMAGE_URL)
    val fotoUrl: StateFlow<String> = _fotoUrl.asStateFlow()

    private val _fotoPublicId = MutableStateFlow("")
    val fotoPublicId: StateFlow<String> = _fotoPublicId.asStateFlow()

    private val _nombreError = MutableStateFlow<String?>(null)
    val nombreError: StateFlow<String?> = _nombreError.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passError = MutableStateFlow<String?>(null)
    val passError: StateFlow<String?> = _passError.asStateFlow()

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

    fun onPassChange(value: String) {
        _pass.value = value
        _passError.value = null
    }

    fun onRolChange(value: RolTipo) {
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
        val pass = _pass.value.trim()
        val fotoUrl = _fotoUrl.value.trim()
        val fotoPublicId = _fotoPublicId.value.trim()

        registrarLog(TAG, "REGISTRAR: iniciando registro con email = '$email'")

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

        if (pass.isEmpty()) {
            _passError.value = "La contraseña es obligatoria"
            valid = false
        } else if (pass.length < MIN_PASSWORD_LENGTH) {
            _passError.value = "La contraseña debe tener al menos $MIN_PASSWORD_LENGTH caracteres"
            valid = false
        }

        if (!valid) {
            registrarLog(
                TAG,
                "REGISTRAR: validación fallida (nombre='${_nombreError.value}', email='${_emailError.value}', pass='${_passError.value}')"
            )
            return
        }

        viewModelScope.launch {

            _isSaving.value = true
            _mensaje.value = null
            _registrado.value = false

            //Le asignamos Dios, tras buscar en el Firestore, como no estan añadidos aun le hago control de nulo
            val dioses = repository.getDioses().getOrNull().orEmpty()
            val dios = asignarDiosAleatorio(dioses)
            if (dios == null) {
                registrarLog(TAG, "REGISTRAR: no hay dioses disponibles en Firestore")
                _mensaje.value = "Ahora mismo no hay dioses disponibles. Inténtalo más tarde"
                _isSaving.value = false
                return@launch
            }
            registrarLog(TAG, "REGISTRAR: dios protector asignado: ${dios.name}")


            // 1. Crear la cuenta en Firebase Auth (si el email ya existe, falla aquí)
            val auth = authRepository.registerWithEmail(email, pass)
            val authUser = auth.user
            if (authUser == null) {
                registrarLog(TAG, "REGISTRAR: error en Auth: ${auth.errorMessage}")
                _mensaje.value = auth.errorMessage
                _isSaving.value = false
                return@launch
            }

            // 2. Guardar el humano en Firestore
            val humano = Humano(
                id = authUser.localId,
                name = nombre,
                fotoUrl = fotoUrl,
                fotoPublicId = fotoPublicId,
                caracteristicas = Caracteristicas.aleatorias(),
                diosProtectorId = dios.id
            )
            val result = repository.createUser(humano)


            //Funcion para saber si se ha registrado el usuario
            result.fold(
                onSuccess = { creado ->
                    registrarLog(TAG, "REGISTRAR: usuario creado: $creado")
                    Sesion.usuarioActual = creado
                    Sesion.emailActual = authUser.email
                    _nombre.value = ""
                    _email.value = ""
                    _pass.value = ""
                    _rol.value = RolTipo.HUMANO
                    _fotoUrl.value = CloudinaryConfig.SAMPLE_IMAGE_URL
                    _fotoPublicId.value = ""
                    _registrado.value = true
                    _mensaje.value = "Cuenta creada correctamente"
                },
                onFailure = { throwable ->
                    registrarLog(TAG, "REGISTRAR: error al crear usuario: ${throwable.message}")
                    _mensaje.value = mapError(throwable)
                }
            )

            _isSaving.value = false
        }
    }

    //comprobar si el gmail es correcto
    //si no contiene un @gmail o algo parecido no te deja registrarte
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }


    //Saber cual error ocurre
    // y sacar el error por pantalla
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
