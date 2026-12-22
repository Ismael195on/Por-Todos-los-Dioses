package com.example.todoslosdioses.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestorePruebaRepository
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.PruebaRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.model.user.UserBase
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val userRepository: UserRepository = FirestoreUserRepository()
) : ViewModel() {

    private val _selectedImageBytes = MutableStateFlow<ByteArray?>(null)
    val selectedImageBytes = _selectedImageBytes.asStateFlow()

    private val _remoteImageUrl = MutableStateFlow<String?>(null)
    val remoteImageUrl = _remoteImageUrl.asStateFlow()

    private val _isUploading = MutableStateFlow(false)
    val isUploading = _isUploading.asStateFlow()

    private val _diosProtector = MutableStateFlow<UserBase?>(null)
    val diosProtector = _diosProtector.asStateFlow()

    private val pruebaRepository: PruebaRepository = FirestorePruebaRepository()
    private val _numPendientes = MutableStateFlow(0)
    val numPendientes = _numPendientes.asStateFlow()

    fun cargarDatos() {
        cargarFotoActual()
        cargarDiosProtector()
        cargarAvisoPendientes()
    }

    fun cargarFotoActual() {
        if (_selectedImageBytes.value != null) return
        val fotoUrl = Sesion.usuarioActual?.fotoUrl.orEmpty()
        if (fotoUrl.isNotBlank()) {
            _remoteImageUrl.value = fotoUrl
        }
    }

    fun cargarDiosProtector() {
        val humano = Sesion.usuarioActual as? Humano ?: return
        val diosId = humano.diosProtectorId
        if (diosId.isBlank()) return

        viewModelScope.launch {
            _diosProtector.value = userRepository.getUser(diosId).getOrNull()
        }
    }

    fun cargarAvisoPendientes() {
        val humano = Sesion.usuarioActual as? Humano ?: return
        if (!humano.estaVivo || Sesion.avisoPendientes) return
        viewModelScope.launch {
            pruebaRepository.getPruebasPendientes(humano.id).onSuccess {listaPruebas ->
                _numPendientes.value = listaPruebas.size
            }
        }
    }
}
