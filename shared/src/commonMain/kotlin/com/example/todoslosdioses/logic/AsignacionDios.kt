package com.example.todoslosdioses.logic

import com.example.todoslosdioses.model.user.characters.Dios
import kotlin.random.Random

fun asignarDiosAleatorio(dioses: List<Dios>) : Dios?    {
    if (dioses.isEmpty()) {return null}
    return dioses[Random.nextInt(dioses.size)]
}
