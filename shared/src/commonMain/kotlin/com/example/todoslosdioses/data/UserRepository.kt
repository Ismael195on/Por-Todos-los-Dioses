package com.example.todoslosdioses.data

import com.example.todoslosdioses.model.Atributo
import com.example.todoslosdioses.model.user.Caracteristicas
import com.example.todoslosdioses.model.user.UserBase
import com.example.todoslosdioses.model.user.characters.Dios
import com.example.todoslosdioses.model.user.characters.Humano

interface UserRepository {

    suspend fun crearHumanosEnBaseDatos( humanos: List<Humano>, concurrenciaMaxima: Int): Result<List<Humano>>
    //Crear usuario
    suspend fun createUser(humano: Humano): Result<Humano>
    //Recoger Dioses
    suspend fun getDioses() : Result<List<Dios>>
    //Obtener un usuario (humano o dios) por su id
    suspend fun getUser(id: String): Result<UserBase>
    //Recoger Humano (usuario normal)
    suspend fun getHumano(id: String): Result<Humano>

    // Humano aleatorio
    suspend fun getRandomHumano(): Result<Humano?> // temp '?'
    suspend fun getAllHumanos(): Result<List<Humano>>

    suspend fun getHumanosByEstado(estaVivo: Boolean): Result<List<Humano>>

    //Cambiar el destino del humano
    suspend fun actualizarDestino(humanoId: String, destino: Double): Result<Unit>
    //Recoger humanos protegidos por un dios
    suspend fun getHumanosProtegidos(diosId: String): Result<List<Humano>>

    suspend fun getCaracteristicasDios(diosId: String): Result<Caracteristicas>

    suspend fun updateCaracteristicaDios(diosId: String, atributo: Atributo, nuevoValor: Int): Result<Unit>

    suspend fun updateFotoPerfil(userId: String, fotoUrl: String): Result<Unit>

    suspend fun matarHumano(humanoId: String): Result<Unit>
}