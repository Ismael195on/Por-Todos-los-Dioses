package com.example.todoslosdioses.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoslosdioses.data.FirestoreMovieRepository
import com.example.todoslosdioses.data.MovieRepository
import com.example.todoslosdioses.model.Movie
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MovieViewModel(
    private val repository: MovieRepository = FirestoreMovieRepository()
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _titulo = MutableStateFlow("")
    val titulo: StateFlow<String> = _titulo.asStateFlow()

    private val _anio = MutableStateFlow("")
    val anio: StateFlow<String> = _anio.asStateFlow()

    private val _director = MutableStateFlow("")
    val director: StateFlow<String> = _director.asStateFlow()

    private val _tipoPelicula = MutableStateFlow("")
    val tipoPelicula: StateFlow<String> = _tipoPelicula.asStateFlow()

    private val _tituloError = MutableStateFlow<String?>(null)
    val tituloError: StateFlow<String?> = _tituloError.asStateFlow()

    private val _anioError = MutableStateFlow<String?>(null)
    val anioError: StateFlow<String?> = _anioError.asStateFlow()

    private val _directorError = MutableStateFlow<String?>(null)
    val directorError: StateFlow<String?> = _directorError.asStateFlow()

    private val _tipoPeliculaError = MutableStateFlow<String?>(null)
    val tipoPeliculaError: StateFlow<String?> = _tipoPeliculaError.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    private var observeJob: Job? = null

    init {
        observeMovies()
    }

    fun onTituloChange(value: String) {
        _titulo.value = value
        _tituloError.value = null
    }

    fun onAnioChange(value: String) {
        _anio.value = value
        _anioError.value = null
    }

    fun onDirectorChange(value: String) {
        _director.value = value
        _directorError.value = null
    }

    fun onTipoPeliculaChange(value: String) {
        _tipoPelicula.value = value
        _tipoPeliculaError.value = null
    }

    fun clearSaveMessage() {
        _saveMessage.value = null
    }

    fun retry() {
        observeMovies()
    }

    fun saveMovie() {
        if (_isSaving.value) return

        val titulo = _titulo.value.trim()
        val anioText = _anio.value.trim()
        val director = _director.value.trim()
        val tipo = _tipoPelicula.value.trim()

        var valid = true

        if (titulo.isEmpty()) {
            _tituloError.value = "El título es obligatorio"
            valid = false
        }

        val anio = anioText.toIntOrNull()
        if (anioText.isEmpty()) {
            _anioError.value = "El año es obligatorio"
            valid = false
        } else if (anio == null) {
            _anioError.value = "El año debe ser un número entero"
            valid = false
        } else if (anio < MIN_MOVIE_YEAR || anio > MAX_MOVIE_YEAR) {
            _anioError.value = "El año debe estar entre $MIN_MOVIE_YEAR y $MAX_MOVIE_YEAR"
            valid = false
        }

        if (director.isEmpty()) {
            _directorError.value = "El director es obligatorio"
            valid = false
        }

        if (tipo.isEmpty()) {
            _tipoPeliculaError.value = "El tipo de película es obligatorio"
            valid = false
        }

        if (!valid || anio == null) return

        viewModelScope.launch {
            _isSaving.value = true
            _saveMessage.value = null
            val result = repository.addMovie(
                Movie(
                    titulo = titulo,
                    anio = anio,
                    director = director,
                    tipoPelicula = tipo
                )
            )
            result.fold(
                onSuccess = {
                    _titulo.value = ""
                    _anio.value = ""
                    _director.value = ""
                    _tipoPelicula.value = ""
                    _saveMessage.value = "Película guardada correctamente"
                },
                onFailure = { throwable ->
                    _saveMessage.value = mapError(throwable)
                }
            )
            _isSaving.value = false
        }
    }

    private fun observeMovies() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.observeMovies()
                .catch { throwable ->
                    if (throwable is kotlinx.coroutines.CancellationException) throw throwable
                    _error.value = mapError(throwable)
                    _isLoading.value = false
                }
                .collect { list ->
                    _movies.value = list
                    _isLoading.value = false
                    _error.value = null
                }
        }
    }

    private fun mapError(throwable: Throwable): String {
        val message = throwable.message.orEmpty()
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

    companion object {
        const val MIN_MOVIE_YEAR = 1888
        const val MAX_MOVIE_YEAR = 2100
    }
}
