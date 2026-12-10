package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.Movie
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun observeMovies(): Flow<List<Movie>>
    suspend fun addMovie(movie: Movie): Result<Movie>
}
