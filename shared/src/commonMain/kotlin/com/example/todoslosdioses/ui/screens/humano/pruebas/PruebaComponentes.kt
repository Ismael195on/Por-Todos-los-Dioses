package com.example.todoslosdioses.ui.screens.humano.pruebas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoslosdioses.model.prueba.PruebaBase
import com.example.todoslosdioses.model.prueba.PruebaConAtributo
import com.example.todoslosdioses.ui.util.texto

//datos de una prueba

@Composable
fun PruebaInfo(
    prueba: PruebaBase,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = prueba.tipo.texto(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = prueba.descripcionOrPregunta,
            style = MaterialTheme.typography.titleMedium
        )
        //Solo las que tienen atributo (puntual, valoración y elección)
        if (prueba is PruebaConAtributo) {
            Text("Atributo: ${prueba.atributo.texto()}")
        }
        Text("Si aciertas: ${prueba.destinoAcierto}  ·  Si fallas: ${prueba.destinoFallo}")
    }
}