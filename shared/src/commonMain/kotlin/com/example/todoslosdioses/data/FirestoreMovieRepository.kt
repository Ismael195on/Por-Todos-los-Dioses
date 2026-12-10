package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.Movie
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private const val COLLECTION_NAME = "peliculas"

@Serializable
private data class MovieDocument(
    val titulo: String,
    val anio: Int,
    val director: String,
    val tipoPelicula: String
)

class FirestoreMovieRepository : MovieRepository {

    private val collection = Firebase.firestore.collection(COLLECTION_NAME)

    override fun observeMovies(): Flow<List<Movie>> {
        return collection.snapshots.map { snapshot ->
            snapshot.documents.map { doc -> doc.toMovie() }
                .sortedBy { it.titulo.lowercase() }
        }
    }

    override suspend fun addMovie(movie: Movie): Result<Movie> {
        return try {
            val document = MovieDocument(
                titulo = movie.titulo.trim(),
                anio = movie.anio,
                director = movie.director.trim(),
                tipoPelicula = movie.tipoPelicula.trim()
            )
            val ref = collection.add(document)
            Result.success(
                movie.copy(
                    id = ref.id,
                    titulo = document.titulo,
                    director = document.director,
                    tipoPelicula = document.tipoPelicula
                )
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }
}

private fun DocumentSnapshot.toMovie(): Movie {
    val titulo = readStringField("titulo")
    val anio = readIntField("anio")
    val director = readStringField("director")
    val tipoPelicula = readStringField("tipoPelicula")

    return Movie(
        id = id,
        titulo = titulo,
        anio = anio,
        director = director,
        tipoPelicula = tipoPelicula
    )
}

private fun DocumentSnapshot.readStringField(field: String): String {
    val value = runCatching { get<String>(field) }.getOrElse {
        throw IllegalStateException("El campo '$field' falta o no es texto válido en el documento '$id'")
    }
    return value
}

private fun DocumentSnapshot.readIntField(field: String): Int {
    val value = runCatching { get<Long>(field).toInt() }
        .recoverCatching { get<Int>(field) }
        .recoverCatching { get<Double>(field).toInt() }
        .recoverCatching {
            val raw = get<String>(field).trim()
            raw.toInt()
        }
        .getOrElse {
            throw IllegalStateException("El campo '$field' falta o no es un número válido en el documento '$id'")
        }
    return value
}
