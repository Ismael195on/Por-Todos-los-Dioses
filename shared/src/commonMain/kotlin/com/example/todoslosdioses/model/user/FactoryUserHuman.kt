package com.example.todoslosdioses.model.user

import com.example.todoslosdioses.model.user.characters.Humano
import dev.gitlive.firebase.firestore.Timestamp
import java.util.UUID
import kotlin.random.Random

object FactoryUserHuman {
    private val nombresDisponibles = listOf(
        "Ivanukis",
        "Giovannyakas",
        "Ismaelakos",
        "Danielokis",
        "Gabrielakas",
        "Jorgepoulus",
        "Adanakas",
        "Alvarinides",
        "JuanCaravantekadis",
        "JuanMariakhalates",
        "Borjadopulos",
        "Davidakas",
        "Gregorykidis"
    )

    fun crear(
        id: String = UUID.randomUUID().toString(),
        name: String = nombresDisponibles.random(),
        verificado: Boolean = false,
        fotoUrl: String = "",
        fotoPublicId: String = "",
        caracteristicas: Caracteristicas = Caracteristicas(),
        diosProtectorId: String = "",
        destinoNeto: Double = 0.0,
        fechaMuerte: Timestamp? = null,
        estaVivo: Boolean = true
    ): Humano = Humano(
        id = id,
        name = name,
        verificado = verificado,
        fotoUrl = fotoUrl,
        fotoPublicId = fotoPublicId,
        caracteristicas = caracteristicas,
        diosProtectorId = diosProtectorId,
        destinoNeto = destinoNeto,
        fechaMuerte = fechaMuerte,
        estaVivo = estaVivo
    )

    fun crearAleatorio(
        random: Random = Random.Default,
        incluirFallecidos: Boolean = true
    ): Humano {
        val estaVivo = if (incluirFallecidos) random.nextBoolean() else true
        val fechaMuerte = if (!estaVivo) {
            val ahoraSegundos = System.currentTimeMillis() / 1000L
            val offsetSegundos = random.nextLong(1L, 365L * 24 * 60 * 60)
            Timestamp(seconds = ahoraSegundos - offsetSegundos, nanoseconds = 0)
        } else {
            null
        }

        return Humano(
            id = UUID.randomUUID().toString(),
            name = nombresDisponibles.random(random),
            verificado = random.nextBoolean(),
            fotoUrl = "",
            fotoPublicId = "",
            caracteristicas = Caracteristicas(),
            diosProtectorId = "dios_${random.nextInt(1, 13)}",
            destinoNeto = random.nextDouble(-100.0, 100.0),
            fechaMuerte = fechaMuerte,
            estaVivo = estaVivo
        )
    }

    fun crearLote(
        cantidad: Int,
        sinRepetirNombre: Boolean = false,
        random: Random = Random.Default
    ): List<Humano> {
        require(cantidad >= 0) { "La cantidad no puede ser negativa" }

        val pool = if (sinRepetirNombre) {
            require(cantidad <= nombresDisponibles.size) {
                "Solo hay ${nombresDisponibles.size} nombres disponibles sin repetir"
            }
            nombresDisponibles.shuffled(random).take(cantidad)
        } else {
            List(cantidad) { nombresDisponibles.random(random) }
        }

        return pool.map { nombre ->
            crearAleatorio(random = random).copy(name = nombre)
        }
    }
}
