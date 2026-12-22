package com.example.todoslosdioses.ui.screens.cloudinary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreUserRepository
import com.example.todoslosdioses.data.UserRepository
import com.example.todoslosdioses.data.cloudinary.CloudinaryConfig
import com.example.todoslosdioses.data.cloudinary.CloudinaryUploader
import com.example.todoslosdioses.data.cloudinary.createHttpClient
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano
import com.example.todoslosdioses.ui.screens.helpers.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CloudinaryViewModel(
    private val userRepository: UserRepository = FirestoreUserRepository()
) : ViewModel() {
    private val uploader = CloudinaryUploader(createHttpClient())

    private val _selectedImageBytes = MutableStateFlow<ByteArray?>(null)
    val selectedImageBytes = _selectedImageBytes.asStateFlow()

    private val _remoteImageUrl = MutableStateFlow<String?>(null)
    val remoteImageUrl = _remoteImageUrl.asStateFlow()

    private val _isUploading = MutableStateFlow(false)
    val isUploading = _isUploading.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    fun cargarFotoActual() {
        if (_selectedImageBytes.value != null) return
        _remoteImageUrl.value = Sesion.usuarioActual?.fotoUrl?.takeIf { it.isNotBlank() }
    }

    //Se llama al cerrar sesion, para que el siguiente usuario no vea la foto del anterior BUGFIX
    fun limpiar() {
        _selectedImageBytes.value = null
        _remoteImageUrl.value = null
        _statusMessage.value = null
    }

    fun onImageSelected(bytes: ByteArray) {
        _selectedImageBytes.value = bytes
        _remoteImageUrl.value = null
        _statusMessage.value = "Imagen seleccionada (${bytes.size / 1024} KB)"
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun uploadSelectedImage() {
        val bytes = _selectedImageBytes.value
        if (bytes == null) {
            _statusMessage.value = "Primero selecciona una imagen"
            return
        }

        val usuario = Sesion.usuarioActual
        if (usuario == null) {
            _statusMessage.value = "No hay sesión activa"
            return
        }

        viewModelScope.launch {
            _isUploading.value = true
            _statusMessage.value = "Subiendo imagen a Cloudinary..."
            try {
                val url = uploader.uploadImage(bytes)
                userRepository.updateFotoPerfil(usuario.id, url)
                    .onSuccess {
                        usuario.fotoUrl = url
                        Sesion.usuarioActual = usuario
                        _remoteImageUrl.value = url
                        _statusMessage.value = "Imagen subida correctamente"
                    }
                    .onFailure { e ->
                        _statusMessage.value = "Imagen subida, pero error al guardar: ${e.message ?: "desconocido"}"
                    }
            } catch (e: Exception) {
                _statusMessage.value = e.message ?: "Error desconocido al subir"
            } finally {
                _isUploading.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        uploader.close()
    }
}