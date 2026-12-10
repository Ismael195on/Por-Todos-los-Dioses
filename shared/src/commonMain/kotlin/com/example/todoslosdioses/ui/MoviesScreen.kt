package com.example.todoslosdioses.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.todoslosdioses.model.Movie
import com.example.todoslosdioses.viewmodel.MovieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesScreen(
    modifier: Modifier = Modifier,
    viewModel: MovieViewModel = viewModel { MovieViewModel() }
) {
    val movies by viewModel.movies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val titulo by viewModel.titulo.collectAsState()
    val anio by viewModel.anio.collectAsState()
    val director by viewModel.director.collectAsState()
    val tipoPelicula by viewModel.tipoPelicula.collectAsState()
    val tituloError by viewModel.tituloError.collectAsState()
    val anioError by viewModel.anioError.collectAsState()
    val directorError by viewModel.directorError.collectAsState()
    val tipoPeliculaError by viewModel.tipoPeliculaError.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val saveMessage by viewModel.saveMessage.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                title = { Text("Películas") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MovieForm(
                    titulo = titulo,
                    anio = anio,
                    director = director,
                    tipoPelicula = tipoPelicula,
                    tituloError = tituloError,
                    anioError = anioError,
                    directorError = directorError,
                    tipoPeliculaError = tipoPeliculaError,
                    isSaving = isSaving,
                    saveMessage = saveMessage,
                    onTituloChange = viewModel::onTituloChange,
                    onAnioChange = viewModel::onAnioChange,
                    onDirectorChange = viewModel::onDirectorChange,
                    onTipoPeliculaChange = viewModel::onTipoPeliculaChange,
                    onSave = viewModel::saveMovie
                )
            }

            item {
                Text(
                    text = "Listado de películas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            when {
                isLoading -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Cargando películas...")
                        }
                    }
                }

                error != null -> {
                    item {
                        ErrorBlock(
                            message = error ?: "Error desconocido",
                            onRetry = viewModel::retry
                        )
                    }
                }

                movies.isEmpty() -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(
                                text = "No hay películas registradas todavía.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                else -> {
                    items(movies, key = { it.id }) { movie ->
                        MovieCard(movie = movie)
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieForm(
    titulo: String,
    anio: String,
    director: String,
    tipoPelicula: String,
    tituloError: String?,
    anioError: String?,
    directorError: String?,
    tipoPeliculaError: String?,
    isSaving: Boolean,
    saveMessage: String?,
    onTituloChange: (String) -> Unit,
    onAnioChange: (String) -> Unit,
    onDirectorChange: (String) -> Unit,
    onTipoPeliculaChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Nueva película",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = onTituloChange,
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = tituloError != null,
                supportingText = { FieldError(tituloError) }
            )

            OutlinedTextField(
                value = anio,
                onValueChange = onAnioChange,
                label = { Text("Año de estreno") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = anioError != null,
                supportingText = { FieldError(anioError) }
            )

            OutlinedTextField(
                value = director,
                onValueChange = onDirectorChange,
                label = { Text("Director") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = directorError != null,
                supportingText = { FieldError(directorError) }
            )

            OutlinedTextField(
                value = tipoPelicula,
                onValueChange = onTipoPeliculaChange,
                label = { Text("Tipo / género") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = tipoPeliculaError != null,
                supportingText = { FieldError(tipoPeliculaError) }
            )

            Button(
                onClick = onSave,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardando...")
                } else {
                    Text("Guardar película")
                }
            }

            if (!saveMessage.isNullOrBlank()) {
                Text(
                    text = saveMessage,
                    color = if (saveMessage.startsWith("Error") || saveMessage.startsWith("Permiso") || saveMessage.startsWith("Firestore")) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun FieldError(message: String?) {
    if (message != null) {
        Text(text = message)
    }
}

@Composable
private fun MovieCard(movie: Movie) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = movie.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Año: ${movie.anio}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Director: ${movie.director}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Tipo: ${movie.tipoPelicula}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "ID: ${movie.id}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun ErrorBlock(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = "No se pudieron cargar las películas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}

